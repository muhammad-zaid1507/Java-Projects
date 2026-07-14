package com.travelpro.report.dto;

import java.math.BigDecimal;

/** A single row in a sales/profit breakdown (by month, by service type, etc.). */
public record ProfitLine(
        String label,
        BigDecimal sale,
        BigDecimal cost,
        BigDecimal profit,
        long count
) {
    public static ProfitLine of(String label, BigDecimal sale, BigDecimal cost, long count) {
        BigDecimal s = sale != null ? sale : BigDecimal.ZERO;
        BigDecimal c = cost != null ? cost : BigDecimal.ZERO;
        return new ProfitLine(label, s, c, s.subtract(c), count);
    }
}
