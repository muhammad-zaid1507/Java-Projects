package com.travelpro.report.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** High-level numbers for the dashboard over a date range, in the agency base currency. */
public record DashboardResponse(
        String baseCurrency,
        LocalDate from,
        LocalDate to,
        BigDecimal totalSale,
        BigDecimal totalCost,
        BigDecimal totalProfit,
        long bookingCount,
        BigDecimal totalReceivable,   // customers owe us
        BigDecimal totalPayable,      // we owe suppliers
        List<ProfitLine> byServiceType,
        List<ProfitLine> monthly
) {
}
