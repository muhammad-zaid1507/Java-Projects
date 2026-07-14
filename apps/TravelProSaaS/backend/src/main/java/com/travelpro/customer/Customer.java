package com.travelpro.customer;

import com.travelpro.common.TenantAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * A customer of the agency (traveller or a corporate client). Their running balance
 * lives in the ledger, not here — this is just the profile.
 */
@Entity
@Table(name = "customer")
@Getter
@Setter
public class Customer extends TenantAwareEntity {

    @Column(nullable = false)
    private String name;

    private String email;
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CustomerType type = CustomerType.INDIVIDUAL;

    /** Passport or national ID number, for ticketing/visa. */
    private String documentNumber;

    private String address;

    @Column(length = 1000)
    private String notes;

    @Column(nullable = false)
    private boolean active = true;

    public enum CustomerType {
        INDIVIDUAL, COMPANY
    }
}
