package com.travelpro.report.projection;

import java.math.BigDecimal;

/** Sale/cost totals grouped by calendar month. */
public interface MonthlySalesView {
    Integer getYr();
    Integer getMon();
    BigDecimal getTotalSale();
    BigDecimal getTotalCost();
    Long getBookingCount();
}
