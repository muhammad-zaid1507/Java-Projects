package com.travelpro.common;

import com.travelpro.tenant.TenantContext;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import lombok.Setter;

/**
 * Base for every tenant-scoped entity. Carries the {@code tenant_id} column and,
 * on first save, stamps it from the current {@link TenantContext} if not already set.
 * Read-side scoping is enforced explicitly in each repository query.
 */
@MappedSuperclass
@Getter
@Setter
public abstract class TenantAwareEntity extends BaseEntity {

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private Long tenantId;

    @PrePersist
    void stampTenant() {
        if (tenantId == null) {
            tenantId = TenantContext.requireTenantId();
        }
    }
}
