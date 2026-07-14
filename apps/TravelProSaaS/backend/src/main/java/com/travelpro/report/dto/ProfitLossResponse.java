package com.travelpro.report.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Profit/loss over a range, broken down by service type with grand totals. */
public record ProfitLossResponse(
        String baseCurrency,
        LocalDate from,
        LocalDate to,
        List<ProfitLine> byServiceType,
        BigDecimal totalSale,
        BigDecimal totalCost,
        BigDecimal totalProfit,
        long bookingCount
) {
}
