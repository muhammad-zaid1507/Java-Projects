package com.travelpro.platform.dto;

import java.math.BigDecimal;
import java.time.Instant;

/** One agency's snapshot for the platform admin console. */
public record TenantSummaryResponse(
        Long id,
        String name,
        String slug,
        String contactEmail,
        String contactPhone,
        String baseCurrency,
        String status,
        long userCount,
        long bookingCount,
        BigDecimal totalSaleThisYear,
        BigDecimal totalProfitThisYear,
        Instant createdAt
) {
}
