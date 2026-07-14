package com.hotel.hms.repository;

import com.hotel.hms.entity.Agent;
import com.hotel.hms.entity.Customer;
import com.hotel.hms.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
    List<LedgerEntry> findByCustomerOrderByEntryDateAscIdAsc(Customer customer);

    @Query("SELECT COALESCE(SUM(le.debit) - SUM(le.credit), 0) FROM LedgerEntry le WHERE le.customer = :customer")
    BigDecimal calculateBalance(Customer customer);

    @Query("SELECT COALESCE(SUM(le.debit) - SUM(le.credit), 0) FROM LedgerEntry le WHERE le.customer.agent = :agent")
    BigDecimal calculateAgentBalance(Agent agent);

    @Query("SELECT le FROM LedgerEntry le WHERE le.customer.agent = :agent ORDER BY le.entryDate DESC, le.id DESC")
    List<LedgerEntry> findByAgent(Agent agent);

    @Query("SELECT le FROM LedgerEntry le WHERE le.booking.id = :bookingId AND le.entryType = 'CHARGE'")
    java.util.Optional<LedgerEntry> findChargeByBookingId(Long bookingId);
}
