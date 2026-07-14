package com.travelpro.customer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Every method is tenant-scoped by requiring tenantId, so one agency can never read
 * another agency's customers even if it guesses an id.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByIdAndTenantId(Long id, Long tenantId);

    java.util.List<Customer> findByTenantId(Long tenantId);

    @Query("""
            SELECT c FROM Customer c
            WHERE c.tenantId = :tenantId
              AND (:search IS NULL OR :search = ''
                   OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(c.phone) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Customer> search(@Param("tenantId") Long tenantId,
                          @Param("search") String search,
                          Pageable pageable);
}
