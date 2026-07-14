package com.travelpro.platform.dto;

import com.travelpro.tenant.Tenant;
import jakarta.validation.constraints.NotNull;

public record TenantStatusUpdateRequest(
        @NotNull Tenant.TenantStatus status
) {
}
