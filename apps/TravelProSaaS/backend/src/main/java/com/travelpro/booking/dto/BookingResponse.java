package com.travelpro.booking.dto;

import com.travelpro.booking.Booking;
import com.travelpro.booking.HotelBooking;
import com.travelpro.booking.Ticket;
import com.travelpro.booking.Visa;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Flattened view of any booking. Common money fields plus a {@code details} map holding
 * the type-specific fields, so the frontend can render one shape per service type.
 */
public record BookingResponse(
        Long id,
        String serviceType,
        Long customerId,
        Long supplierId,
        String reference,
        String status,
        LocalDate bookingDate,
        String currency,
        BigDecimal exchangeRate,
        BigDecimal costAmount,
        BigDecimal saleAmount,
        BigDecimal profit,
        BigDecimal costAmountBase,
        BigDecimal saleAmountBase,
        BigDecimal profitBase,
        String notes,
        Map<String, Object> details,
        Instant createdAt
) {
    public static BookingResponse from(Booking b) {
        return new BookingResponse(
                b.getId(),
                b.getServiceType() != null ? b.getServiceType().name() : null,
                b.getCustomerId(),
                b.getSupplierId(),
                b.getReference(),
                b.getStatus().name(),
                b.getBookingDate(),
                b.getCurrency(),
                b.getExchangeRate(),
                b.getCostAmount(),
                b.getSaleAmount(),
                b.getProfit(),
                b.getCostAmountBase(),
                b.getSaleAmountBase(),
                b.getProfitBase(),
                b.getNotes(),
                detailsOf(b),
                b.getCreatedAt());
    }

    private static Map<String, Object> detailsOf(Booking b) {
        Map<String, Object> d = new LinkedHashMap<>();
        if (b instanceof Ticket t) {
            d.put("pnr", t.getPnr());
            d.put("airline", t.getAirline());
            d.put("ticketNumber", t.getTicketNumber());
            d.put("passengerName", t.getPassengerName());
            d.put("sector", t.getSector());
            d.put("exoNumber", t.getExoNumber());
            d.put("origin", t.getOrigin());
            d.put("destination", t.getDestination());
            d.put("travelDate", t.getTravelDate());
            d.put("returnDate", t.getReturnDate());
        } else if (b instanceof Visa v) {
            d.put("applicantName", v.getApplicantName());
            d.put("passportNumber", v.getPassportNumber());
            d.put("country", v.getCountry());
            d.put("visaType", v.getVisaType());
            d.put("applicationStatus", v.getApplicationStatus());
            d.put("applicationDate", v.getApplicationDate());
            d.put("expiryDate", v.getExpiryDate());
        } else if (b instanceof HotelBooking h) {
            d.put("guestName", h.getGuestName());
            d.put("hotelName", h.getHotelName());
            d.put("city", h.getCity());
            d.put("checkInDate", h.getCheckInDate());
            d.put("checkOutDate", h.getCheckOutDate());
            d.put("rooms", h.getRooms());
            d.put("nights", h.getNights());
            d.put("roomType", h.getRoomType());
        }
        return d;
    }
}
