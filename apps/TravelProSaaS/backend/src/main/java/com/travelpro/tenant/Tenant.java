package com.travelpro.tenant;

import com.travelpro.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * An agency (the tenant). This row is the root every other tenant-scoped record points at.
 * The Tenant table itself is NOT tenant-scoped.
 */
@Entity
@Table(name = "tenant")
@Getter
@Setter
public class Tenant extends BaseEntity {

    @Column(nullable = false)
    private String name;

    /** URL-safe unique handle for the agency, e.g. "skyline-travels". */
    @Column(nullable = false, unique = true)
    private String slug;

    private String contactEmail;
    private String contactPhone;

    /** Default currency this agency prices in; individual transactions may differ. */
    @Column(nullable = false, length = 3)
    private String baseCurrency = "USD";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TenantStatus status = TenantStatus.ACTIVE;

    public enum TenantStatus {
        ACTIVE, SUSPENDED, TRIAL
    }
}
