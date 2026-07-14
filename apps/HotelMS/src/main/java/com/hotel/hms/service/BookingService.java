package com.hotel.hms.service;

import com.hotel.hms.entity.*;
import com.hotel.hms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final AgentRepository agentRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final GulnarLedgerService gulnarLedgerService;

    public BookingService(BookingRepository bookingRepository, CustomerRepository customerRepository,
                          AgentRepository agentRepository, LedgerEntryRepository ledgerEntryRepository,
                          GulnarLedgerService gulnarLedgerService) {
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.agentRepository = agentRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.gulnarLedgerService = gulnarLedgerService;
    }

    public String generateVoucherNo() {
        int year = java.time.LocalDate.now().getYear();
        String prefix = String.valueOf(year);
        Integer max = bookingRepository.findMaxVoucherNumberForYear(prefix + "%");
        int next = (max == null ? 0 : max) + 1;
        return String.format("%d%02d", year, next);
    }

    public Booking createBooking(Booking booking, Long agentId, Long customerId) {
        Agent agent = agentRepository.findById(agentId).orElseThrow();
        Customer customer = customerRepository.findById(customerId).orElseThrow();
        booking.setAgent(agent);
        booking.setCustomer(customer);
        if (booking.getVoucherNo() == null || booking.getVoucherNo().isBlank()) {
            booking.setVoucherNo(generateVoucherNo());
        }
        // auto-fill purchase price from room type if not overridden
        if (booking.getPurchasePricePerNight() == null || booking.getPurchasePricePerNight().compareTo(BigDecimal.ZERO) == 0) {
            booking.setPurchasePricePerNight(booking.getRoomType().getPricePerNight());
        }
        booking.calculate();
        Booking saved = bookingRepository.save(booking);
        postChargeEntry(saved);
        gulnarLedgerService.postBookingCharge(saved);
        return saved;
    }

    public Booking updateBooking(Long id, Booking updated, Long agentId, Long customerId) {
        Booking existing = bookingRepository.findById(id).orElseThrow();
        Customer oldCustomer = existing.getCustomer();

        Agent agent = agentRepository.findById(agentId).orElseThrow();
        Customer newCustomer = customerRepository.findById(customerId).orElseThrow();
        existing.setAgent(agent);
        existing.setCustomer(newCustomer);

        existing.setCheckIn(updated.getCheckIn());
        existing.setCheckOut(updated.getCheckOut());
        existing.setNoOfRooms(updated.getNoOfRooms());
        existing.setRoomType(updated.getRoomType());
        existing.setNotes(updated.getNotes());
        existing.setGuestName(updated.getGuestName());
        if (updated.getSalePricePerNight() != null && updated.getSalePricePerNight().compareTo(BigDecimal.ZERO) > 0) {
            existing.setSalePricePerNight(updated.getSalePricePerNight());
        }
        if (updated.getPurchasePricePerNight() != null && updated.getPurchasePricePerNight().compareTo(BigDecimal.ZERO) > 0) {
            existing.setPurchasePricePerNight(updated.getPurchasePricePerNight());
        }
        existing.calculate();
        Booking saved = bookingRepository.save(existing);

        // Update the original CHARGE entry — move to new customer if changed, update amount
        BigDecimal newSaleAmount = saved.getSaleAmount() != null ? saved.getSaleAmount() : BigDecimal.ZERO;
        ledgerEntryRepository.findChargeByBookingId(saved.getId()).ifPresent(charge -> {
            charge.setCustomer(newCustomer);
            charge.setDebit(newSaleAmount);
            charge.setDescription("Booking: " + saved.getVoucherNo()
                + " | " + saved.getRoomType().getName()
                + " x" + saved.getNoOfRooms()
                + " | " + saved.getCheckIn() + " → " + saved.getCheckOut()
                + (saved.getGuestName() != null && !saved.getGuestName().isBlank() ? " | Guest: " + saved.getGuestName() : ""));
            ledgerEntryRepository.save(charge);
        });

        // Recalculate balances — old customer too if customer changed
        if (!oldCustomer.getId().equals(newCustomer.getId())) {
            recalculateBalances(oldCustomer);
        }
        recalculateBalances(newCustomer);

        // Update Gulnar ledger CHARGE entry too
        gulnarLedgerService.updateBookingCharge(saved);
        return saved;
    }

    private void recalculateBalances(com.hotel.hms.entity.Customer customer) {
        List<LedgerEntry> entries = ledgerEntryRepository.findByCustomerOrderByEntryDateAscIdAsc(customer);
        BigDecimal running = BigDecimal.ZERO;
        for (LedgerEntry e : entries) {
            running = running.add(e.getDebit()).subtract(e.getCredit());
            e.setRunningBalance(running);
            ledgerEntryRepository.save(e);
        }
        customer.setBalance(running);
        customerRepository.save(customer);
    }

    public void cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id).orElseThrow();
        if (booking.getStatus() == Booking.Status.CANCELLED) {
            return; // already cancelled — prevent duplicate entries
        }
        booking.setStatus(Booking.Status.CANCELLED);
        bookingRepository.save(booking);
        gulnarLedgerService.postCancellation(booking);

        LedgerEntry entry = new LedgerEntry();
        entry.setCustomer(booking.getCustomer());
        entry.setBooking(booking);
        entry.setEntryType(LedgerEntry.EntryType.CANCELLATION);
        entry.setCredit(booking.getSaleAmount());
        entry.setDescription("Cancelled: " + booking.getVoucherNo());
        entry.setReference(booking.getVoucherNo());
        saveLedgerEntry(entry);
        // Recalculate so all prior row running balances stay correct
        recalculateBalances(booking.getCustomer());
    }

    private void postChargeEntry(Booking booking) {
        LedgerEntry entry = new LedgerEntry();
        entry.setCustomer(booking.getCustomer());
        entry.setBooking(booking);
        entry.setEntryType(LedgerEntry.EntryType.CHARGE);
        // Ledger uses sale amount — what the agent owes to the hotel
        entry.setDebit(booking.getSaleAmount());
        String guest = (booking.getGuestName() != null && !booking.getGuestName().isBlank())
            ? " | Guest: " + booking.getGuestName() : "";
        entry.setDescription("Booking: " + booking.getVoucherNo() +
            " | " + booking.getRoomType().getName() +
            " x" + booking.getNoOfRooms() +
            " | " + booking.getCheckIn() + " → " + booking.getCheckOut() + guest);
        entry.setReference(booking.getVoucherNo());
        saveLedgerEntry(entry);
    }

    private void saveLedgerEntry(LedgerEntry entry) {
        BigDecimal balance = ledgerEntryRepository.calculateBalance(entry.getCustomer());
        BigDecimal newBalance = balance.add(entry.getDebit()).subtract(entry.getCredit());
        entry.setRunningBalance(newBalance);
        ledgerEntryRepository.save(entry);
        entry.getCustomer().setBalance(newBalance);
        customerRepository.save(entry.getCustomer());
    }

    public void recordPayment(Long customerId, BigDecimal amount, LocalDate date, String notes) {
        Customer customer = customerRepository.findById(customerId).orElseThrow();
        LedgerEntry entry = new LedgerEntry();
        entry.setCustomer(customer);
        entry.setEntryType(LedgerEntry.EntryType.PAYMENT);
        entry.setCredit(amount);
        entry.setEntryDate(date);
        entry.setDescription(notes != null && !notes.isBlank() ? notes : "Payment received");
        saveLedgerEntry(entry);
    }

    public List<Booking> getAllBookings() {
        autoUpdateStatuses();
        return bookingRepository.findAllOrderByCreatedDateDesc();
    }

    public List<Booking> search(String q, Long agentId, String status, LocalDate fromDate, LocalDate toDate) {
        autoUpdateStatuses();
        Booking.Status s = (status != null && !status.isBlank()) ? Booking.Status.valueOf(status) : null;
        String searchStr = (q != null && !q.isBlank()) ? q : null;
        return bookingRepository.search(searchStr, agentId, s, fromDate, toDate);
    }

    private void autoUpdateStatuses() {
        bookingRepository.bulkUpdateCheckedOut(LocalDate.now());
    }

    public java.math.BigDecimal revenueThisMonth() {
        LocalDate start = LocalDate.now().withDayOfMonth(1);
        LocalDate end = LocalDate.now();
        java.math.BigDecimal r = bookingRepository.sumRevenueInRange(start, end);
        return r != null ? r : java.math.BigDecimal.ZERO;
    }

    public Optional<Booking> findById(Long id) {
        return bookingRepository.findById(id);
    }

    public List<Booking> findOccupiedOnDate(LocalDate date) {
        return bookingRepository.findOccupiedOnDate(date);
    }

    public List<Booking> findBookingsInRange(LocalDate start, LocalDate end) {
        return bookingRepository.findBookingsInRange(start, end);
    }

    public List<Booking> findByAgent(Agent agent) {
        return bookingRepository.findByAgentOrderByCheckInDesc(agent);
    }

    public List<Booking> findCheckInsOnDate(LocalDate date) {
        return bookingRepository.findCheckInsOnDate(date);
    }

    public List<Booking> findCheckOutsOnDate(LocalDate date) {
        return bookingRepository.findCheckOutsOnDate(date);
    }
}
