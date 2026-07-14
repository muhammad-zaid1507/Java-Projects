package com.travelpro.report.projection;

import java.math.BigDecimal;

/** Aggregate sale/cost totals and count over a set of bookings. */
public interface SalesSummaryView {
    BigDecimal getTotalSale();
    BigDecimal getTotalCost();
    Long getBookingCount();
}
