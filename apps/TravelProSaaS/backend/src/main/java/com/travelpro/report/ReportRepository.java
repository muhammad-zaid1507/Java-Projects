package com.travelpro.report;

import com.travelpro.booking.Booking;
import com.travelpro.report.projection.MonthlySalesView;
import com.travelpro.report.projection.SalesSummaryView;
import com.travelpro.report.projection.ServiceTypeSalesView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * Reporting aggregates over bookings. Cancelled bookings are excluded everywhere, and all
 * amounts are the base-currency figures so multi-currency deals roll up correctly.
 */
public interface ReportRepository extends JpaRepository<Booking, Long> {

    @Query("""
            SELECT COALESCE(SUM(b.saleAmountBase), 0) AS totalSale,
                   COALESCE(SUM(b.costAmountBase), 0) AS totalCost,
                   COUNT(b)                           AS bookingCount
            FROM Booking b
            WHERE b.tenantId = :tenantId
              AND b.status <> com.travelpro.booking.BookingStatus.CANCELLED
              AND b.bookingDate >= :from
              AND b.bookingDate <= :to
            """)
    SalesSummaryView summary(@Param("tenantId") Long tenantId,
                             @Param("from") LocalDate from,
                             @Param("to") LocalDate to);

    @Query("""
            SELECT YEAR(b.bookingDate)  AS yr,
                   MONTH(b.bookingDate) AS mon,
                   COALESCE(SUM(b.saleAmountBase), 0) AS totalSale,
                   COALESCE(SUM(b.costAmountBase), 0) AS totalCost,
                   COUNT(b)                           AS bookingCount
            FROM Booking b
            WHERE b.tenantId = :tenantId
              AND b.status <> com.travelpro.booking.BookingStatus.CANCELLED
              AND b.bookingDate >= :from
              AND b.bookingDate <= :to
            GROUP BY YEAR(b.bookingDate), MONTH(b.bookingDate)
            ORDER BY YEAR(b.bookingDate), MONTH(b.bookingDate)
            """)
    List<MonthlySalesView> monthly(@Param("tenantId") Long tenantId,
                                   @Param("from") LocalDate from,
                                   @Param("to") LocalDate to);

    @Query("""
            SELECT b.serviceType AS serviceType,
                   COALESCE(SUM(b.saleAmountBase), 0) AS totalSale,
                   COALESCE(SUM(b.costAmountBase), 0) AS totalCost,
                   COUNT(b)                           AS bookingCount
            FROM Booking b
            WHERE b.tenantId = :tenantId
              AND b.status <> com.travelpro.booking.BookingStatus.CANCELLED
              AND b.bookingDate >= :from
              AND b.bookingDate <= :to
            GROUP BY b.serviceType
            """)
    List<ServiceTypeSalesView> byServiceType(@Param("tenantId") Long tenantId,
                                             @Param("from") LocalDate from,
                                             @Param("to") LocalDate to);
}
