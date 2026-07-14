package com.travelpro.booking;

/** The kind of service sold. Stored as the discriminator on the booking table. */
public enum ServiceType {
    TICKET, VISA, HOTEL
}
