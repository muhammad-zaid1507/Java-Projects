package com.travelpro.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    /** Login lookup: email is globally searched, then tenant is derived from the matched user. */
    Optional<User> findByEmailAndEnabledTrue(String email);

    Optional<User> findByTenantIdAndEmail(Long tenantId, String email);

    boolean existsByTenantIdAndEmail(Long tenantId, String email);

    long countByTenantId(Long tenantId);

    java.util.List<User> findByTenantIdOrderByFullNameAsc(Long tenantId);

    java.util.Optional<User> findByIdAndTenantId(Long id, Long tenantId);
}
