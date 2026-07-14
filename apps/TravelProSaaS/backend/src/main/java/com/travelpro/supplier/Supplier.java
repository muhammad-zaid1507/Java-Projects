package com.travelpro.supplier;

import com.travelpro.common.TenantAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * A vendor the agency buys services from: an airline/consolidator, a visa agent,
 * or a hotel/DMC. The agency's payable balance to a supplier lives in the ledger.
 */
@Entity
@Table(name = "supplier")
@Getter
@Setter
public class Supplier extends TenantAwareEntity {

    @Column(nullable = false)
    private String name;

    private String email;
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SupplierType type = SupplierType.OTHER;

    private String address;

    @Column(length = 1000)
    private String notes;

    @Column(nullable = false)
    private boolean active = true;

    public enum SupplierType {
        AIRLINE, CONSOLIDATOR, VISA_AGENT, HOTEL, DMC, OTHER
    }
}
