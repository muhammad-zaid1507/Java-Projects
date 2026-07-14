package com.travelpro.booking;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByIdAndTenantId(Long id, Long tenantId);

    boolean existsByTenantIdAndReference(Long tenantId, String reference);

    long countByTenantId(Long tenantId);

    /** All bookings in a date range, for exports/reports. */
    List<Booking> findByTenantIdAndBookingDateBetweenOrderByBookingDateAscIdAsc(
            Long tenantId, LocalDate from, LocalDate to);

    @Query("""
            SELECT b FROM Booking b
            WHERE b.tenantId = :tenantId
              AND (:serviceType IS NULL OR b.serviceType = :serviceType)
              AND (:customerId IS NULL OR b.customerId = :customerId)
              AND (:status IS NULL OR b.status = :status)
              AND (:from IS NULL OR b.bookingDate >= :from)
              AND (:to IS NULL OR b.bookingDate <= :to)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(b.reference) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY b.bookingDate DESC, b.id DESC
            """)
    Page<Booking> search(@Param("tenantId") Long tenantId,
                         @Param("serviceType") ServiceType serviceType,
                         @Param("customerId") Long customerId,
                         @Param("status") BookingStatus status,
                         @Param("from") LocalDate from,
                         @Param("to") LocalDate to,
                         @Param("search") String search,
                         Pageable pageable);
}
