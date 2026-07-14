package com.travelpro.booking;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/** An air ticket booking. */
@Entity
@DiscriminatorValue("TICKET")
@Getter
@Setter
public class Ticket extends Booking {

    private String pnr;
    private String airline;

    /** The airline ticket number, e.g. "772 2304 123 964". */
    private String ticketNumber;

    /** Passenger name (PAX). */
    private String passengerName;

    /** Full sector as written on the ticket, e.g. "ISB RUH" or "LHE DXB LHE". */
    private String sector;

    /** The agency's own voucher/serial number ("EXO#"), e.g. "7010". */
    private String exoNumber;

    /** Optional structured origin, e.g. "KHI". */
    @Column(name = "origin")
    private String origin;

    /** Optional structured destination, e.g. "JED". */
    @Column(name = "destination")
    private String destination;

    private LocalDate travelDate;
    private LocalDate returnDate;
}
