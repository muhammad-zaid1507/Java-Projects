package com.travelpro.report.projection;

import com.travelpro.booking.ServiceType;

import java.math.BigDecimal;

/** Sale/cost totals grouped by service type (TICKET/VISA/HOTEL). */
public interface ServiceTypeSalesView {
    ServiceType getServiceType();
    BigDecimal getTotalSale();
    BigDecimal getTotalCost();
    Long getBookingCount();
}
