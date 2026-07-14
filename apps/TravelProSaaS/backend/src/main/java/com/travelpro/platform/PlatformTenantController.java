package com.travelpro.platform;

import com.travelpro.platform.dto.TenantStatusUpdateRequest;
import com.travelpro.platform.dto.TenantSummaryResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Cross-agency management console for the platform (vendor) admin. */
@RestController
@RequestMapping("/api/platform/tenants")
public class PlatformTenantController {

    private final PlatformTenantService platformTenantService;

    public PlatformTenantController(PlatformTenantService platformTenantService) {
        this.platformTenantService = platformTenantService;
    }

    @GetMapping
    public List<TenantSummaryResponse> list() {
        return platformTenantService.listTenants();
    }

    @GetMapping("/{id}")
    public TenantSummaryResponse get(@PathVariable Long id) {
        return platformTenantService.getTenant(id);
    }

    @PatchMapping("/{id}/status")
    public TenantSummaryResponse updateStatus(@PathVariable Long id, @Valid @RequestBody TenantStatusUpdateRequest request) {
        return platformTenantService.updateStatus(id, request.status());
    }
}
