package com.travelpro.payment;

import com.travelpro.ledger.AccountType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByIdAndTenantId(Long id, Long tenantId);

    @Query("""
            SELECT p FROM Payment p
            WHERE p.tenantId = :tenantId
              AND (:direction IS NULL OR p.direction = :direction)
              AND (:accountType IS NULL OR p.accountType = :accountType)
              AND (:accountId IS NULL OR p.accountId = :accountId)
              AND (:from IS NULL OR p.paymentDate >= :from)
              AND (:to IS NULL OR p.paymentDate <= :to)
            ORDER BY p.paymentDate DESC, p.id DESC
            """)
    Page<Payment> search(@Param("tenantId") Long tenantId,
                         @Param("direction") PaymentDirection direction,
                         @Param("accountType") AccountType accountType,
                         @Param("accountId") Long accountId,
                         @Param("from") LocalDate from,
                         @Param("to") LocalDate to,
                         Pageable pageable);
}
