package com.hotel.hms.repository;

import com.hotel.hms.entity.Agent;
import com.hotel.hms.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByAgent(Agent agent);
    List<Customer> findByAgentOrderByNameAsc(Agent agent);
    Optional<Customer> findByNameIgnoreCaseAndAgent(String name, Agent agent);

    @Query("SELECT c FROM Customer c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%',:q,'%')) AND c.agent.id = :agentId")
    List<Customer> searchByNameAndAgent(String q, Long agentId);

    @Query("SELECT COALESCE(SUM(c.balance), 0) FROM Customer c WHERE c.balance > 0")
    java.math.BigDecimal totalOutstandingBalance();
}
