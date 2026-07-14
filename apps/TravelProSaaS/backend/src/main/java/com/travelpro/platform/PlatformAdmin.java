package com.travelpro.platform;

import com.travelpro.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

/**
 * A platform-level administrator (you, the SaaS vendor) - not scoped to any single agency.
 * Used to manage agency subscriptions across the whole system.
 */
@Entity
@Table(name = "platform_admin", uniqueConstraints = {
        @UniqueConstraint(name = "uk_platform_admin_email", columnNames = {"email"})
})
@Getter
@Setter
public class PlatformAdmin extends BaseEntity {

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private boolean enabled = true;
}
