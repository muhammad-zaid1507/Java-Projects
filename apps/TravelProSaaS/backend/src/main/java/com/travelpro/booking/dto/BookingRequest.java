package com.travelpro.booking.dto;

import com.travelpro.booking.BookingStatus;
import com.travelpro.booking.ServiceType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One flexible payload for creating/updating any booking. Common money + link fields
 * plus optional type-specific groups; the service validates the fields that matter for
 * the chosen {@link ServiceType}.
 */
public record BookingRequest(
        @NotNull ServiceType serviceType,
        @NotNull Long customerId,
        Long supplierId,
        String reference,               // auto-generated if blank
        BookingStatus status,           // defaults to CONFIRMED
        LocalDate bookingDate,          // defaults to today

        // ----- money -----
        String currency,                // defaults to agency base currency
        @PositiveOrZero BigDecimal exchangeRate,   // defaults to 1
        @NotNull @PositiveOrZero BigDecimal costAmount,
        @NotNull @PositiveOrZero BigDecimal saleAmount,
        String notes,

        // ----- TICKET -----
        String pnr,
        String airline,
        String ticketNumber,
        String passengerName,
        String sector,
        String exoNumber,
        String origin,
        String destination,
        LocalDate travelDate,
        LocalDate returnDate,

        // ----- VISA -----
        String applicantName,
        String passportNumber,
        String country,
        String visaType,
        String applicationStatus,
        LocalDate applicationDate,
        LocalDate expiryDate,

        // ----- HOTEL -----
        String guestName,
        String hotelName,
        String city,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        Integer rooms,
        Integer nights,
        String roomType
) {
}
