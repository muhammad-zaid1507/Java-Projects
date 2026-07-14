package com.travelpro.booking;

public enum BookingStatus {
    DRAFT,       // being prepared, not yet confirmed
    CONFIRMED,   // sold to the customer
    CANCELLED,   // voided / refunded
    COMPLETED    // travel/service delivered
}
