package com.travelpro.booking;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/** A visa application/service. */
@Entity
@DiscriminatorValue("VISA")
@Getter
@Setter
public class Visa extends Booking {

    private String applicantName;
    private String passportNumber;
    private String country;
    private String visaType;

    /** Free-text workflow stage, e.g. "SUBMITTED", "APPROVED", "REJECTED". */
    private String applicationStatus;

    private LocalDate applicationDate;
    private LocalDate expiryDate;
}
