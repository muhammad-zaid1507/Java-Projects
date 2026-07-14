package com.travelpro.booking;

import com.travelpro.booking.dto.BookingRequest;
import com.travelpro.booking.dto.BookingResponse;
import com.travelpro.common.exception.BadRequestException;
import com.travelpro.common.exception.ResourceNotFoundException;
import com.travelpro.customer.CustomerRepository;
import com.travelpro.ledger.LedgerPostingService;
import com.travelpro.supplier.SupplierRepository;
import com.travelpro.tenant.TenantContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;
    private final LedgerPostingService ledgerPostingService;

    public BookingService(BookingRepository bookingRepository,
                          CustomerRepository customerRepository,
                          SupplierRepository supplierRepository,
                          LedgerPostingService ledgerPostingService) {
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.supplierRepository = supplierRepository;
        this.ledgerPostingService = ledgerPostingService;
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> list(ServiceType serviceType, Long customerId, BookingStatus status,
                                      LocalDate from, LocalDate to, String search, Pageable pageable) {
        return bookingRepository.search(TenantContext.requireTenantId(), serviceType, customerId,
                        status, from, to, search, pageable)
                .map(BookingResponse::from);
    }

    @Transactional(readOnly = true)
    public BookingResponse get(Long id) {
        return BookingResponse.from(loadOwned(id));
    }

    @Transactional
    public BookingResponse create(BookingRequest req) {
        Booking booking = switch (req.serviceType()) {
            case TICKET -> new Ticket();
            case VISA -> new Visa();
            case HOTEL -> new HotelBooking();
        };
        // The service_type column is owned by the discriminator (read-only field), so set
        // the in-memory value too, otherwise the create response would show it as null.
        booking.setServiceType(req.serviceType());
        applyCommon(booking, req);
        applyTypeSpecific(booking, req);
        booking.setReference(resolveReference(req.serviceType(), req.reference()));
        booking.recomputeBaseAmounts();
        Booking saved = bookingRepository.save(booking);
        postToLedger(saved);
        return BookingResponse.from(saved);
    }

    @Transactional
    public BookingResponse update(Long id, BookingRequest req) {
        Booking booking = loadOwned(id);
        if (booking.getServiceType() != req.serviceType()) {
            throw new BadRequestException("Cannot change the service type of an existing booking");
        }
        applyCommon(booking, req);
        applyTypeSpecific(booking, req);
        if (req.reference() != null && !req.reference().isBlank()) {
            booking.setReference(req.reference().trim());
        }
        booking.recomputeBaseAmounts();
        Booking saved = bookingRepository.save(booking);
        postToLedger(saved);
        return BookingResponse.from(saved);
    }

    @Transactional
    public void delete(Long id) {
        Booking booking = loadOwned(id);
        booking.setStatus(BookingStatus.CANCELLED);
        Booking saved = bookingRepository.save(booking);
        // Cancelled bookings are not "live", so this removes their ledger entries.
        postToLedger(saved);
    }

    /** (Re)posts a booking's customer/supplier ledger entries based on its current state. */
    private void postToLedger(Booking b) {
        boolean live = b.getStatus() == BookingStatus.CONFIRMED
                || b.getStatus() == BookingStatus.COMPLETED;
        ledgerPostingService.postBooking(
                b.getId(), b.getReference(), b.getBookingDate(),
                b.getCustomerId(), b.getSaleAmountBase(),
                b.getSupplierId(), b.getCostAmountBase(), live);
    }

    // ----- helpers -----

    private Booking loadOwned(Long id) {
        return bookingRepository.findByIdAndTenantId(id, TenantContext.requireTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id));
    }

    private void applyCommon(Booking b, BookingRequest req) {
        Long tenantId = TenantContext.requireTenantId();

        // Validate the customer belongs to this agency.
        customerRepository.findByIdAndTenantId(req.customerId(), tenantId)
                .orElseThrow(() -> new BadRequestException("Customer not found: " + req.customerId()));
        b.setCustomerId(req.customerId());

        // Optional supplier, also tenant-checked.
        if (req.supplierId() != null) {
            supplierRepository.findByIdAndTenantId(req.supplierId(), tenantId)
                    .orElseThrow(() -> new BadRequestException("Supplier not found: " + req.supplierId()));
            b.setSupplierId(req.supplierId());
        } else {
            b.setSupplierId(null);
        }

        b.setStatus(req.status() != null ? req.status() : BookingStatus.CONFIRMED);
        b.setBookingDate(req.bookingDate() != null ? req.bookingDate() : LocalDate.now());
        b.setCurrency(req.currency() != null && !req.currency().isBlank()
                ? req.currency().trim().toUpperCase() : "USD");
        b.setExchangeRate(req.exchangeRate() != null ? req.exchangeRate() : BigDecimal.ONE);
        b.setCostAmount(req.costAmount());
        b.setSaleAmount(req.saleAmount());
        b.setNotes(req.notes());
    }

    private void applyTypeSpecific(Booking b, BookingRequest req) {
        if (b instanceof Ticket t) {
            t.setPnr(req.pnr());
            t.setAirline(req.airline());
            t.setTicketNumber(req.ticketNumber());
            t.setPassengerName(req.passengerName());
            t.setSector(req.sector());
            t.setExoNumber(req.exoNumber());
            t.setOrigin(req.origin());
            t.setDestination(req.destination());
            t.setTravelDate(req.travelDate());
            t.setReturnDate(req.returnDate());
        } else if (b instanceof Visa v) {
            v.setApplicantName(req.applicantName());
            v.setPassportNumber(req.passportNumber());
            v.setCountry(req.country());
            v.setVisaType(req.visaType());
            v.setApplicationStatus(req.applicationStatus());
            v.setApplicationDate(req.applicationDate());
            v.setExpiryDate(req.expiryDate());
        } else if (b instanceof HotelBooking h) {
            h.setGuestName(req.guestName());
            h.setHotelName(req.hotelName());
            h.setCity(req.city());
            h.setCheckInDate(req.checkInDate());
            h.setCheckOutDate(req.checkOutDate());
            h.setRooms(req.rooms());
            h.setNights(req.nights());
            h.setRoomType(req.roomType());
        }
    }

    /** Uses the caller's reference if given, else generates a unique one like TKT-000001. */
    private String resolveReference(ServiceType type, String requested) {
        if (requested != null && !requested.isBlank()) {
            return requested.trim();
        }
        Long tenantId = TenantContext.requireTenantId();
        String prefix = switch (type) {
            case TICKET -> "TKT";
            case VISA -> "VIS";
            case HOTEL -> "HTL";
        };
        long seq = bookingRepository.countByTenantId(tenantId) + 1;
        String candidate;
        do {
            candidate = String.format("%s-%06d", prefix, seq++);
        } while (bookingRepository.existsByTenantIdAndReference(tenantId, candidate));
        return candidate;
    }
}
