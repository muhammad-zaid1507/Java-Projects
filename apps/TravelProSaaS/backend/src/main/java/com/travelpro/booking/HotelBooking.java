package com.travelpro.booking;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/** A hotel booking (produces a voucher). */
@Entity
@DiscriminatorValue("HOTEL")
@Getter
@Setter
public class HotelBooking extends Booking {

    private String guestName;
    private String hotelName;
    private String city;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer rooms;
    private Integer nights;
    private String roomType;
}
