package com.hotel.hms.repository;

import com.hotel.hms.entity.Agent;
import com.hotel.hms.entity.GulnarLedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;

public interface GulnarLedgerEntryRepository extends JpaRepository<GulnarLedgerEntry, Long> {

    List<GulnarLedgerEntry> findByAgentOrderByEntryDateAscIdAsc(Agent agent);
    List<GulnarLedgerEntry> findAllByOrderByEntryDateAscIdAsc();

    @Query("SELECT e FROM GulnarLedgerEntry e WHERE e.booking.id = :bookingId AND e.entryType = 'CHARGE'")
    java.util.Optional<GulnarLedgerEntry> findChargeByBookingId(Long bookingId);

    @Query("SELECT e FROM GulnarLedgerEntry e WHERE e.agent = :agent AND e.entryType = 'PAYMENT' AND e.credit = :amount AND e.entryDate = :date AND e.description LIKE %:keyword% ORDER BY e.id DESC")
    List<GulnarLedgerEntry> findVendorPaymentEntry(@org.springframework.data.repository.query.Param("agent") com.hotel.hms.entity.Agent agent, @org.springframework.data.repository.query.Param("amount") java.math.BigDecimal amount, @org.springframework.data.repository.query.Param("date") java.time.LocalDate date, @org.springframework.data.repository.query.Param("keyword") String keyword);

    @Query("SELECT e FROM GulnarLedgerEntry e WHERE e.booking.id = :bookingId")
    List<GulnarLedgerEntry> findByBookingId(@org.springframework.data.repository.query.Param("bookingId") Long bookingId);

    @Query("SELECT COALESCE(SUM(e.debit) - SUM(e.credit), 0) FROM GulnarLedgerEntry e WHERE e.agent = :agent")
    BigDecimal calculateBalance(Agent agent);

    @Query("SELECT COALESCE(SUM(e.debit) - SUM(CASE WHEN e.entryType = 'CANCELLATION' THEN e.credit ELSE 0 END), 0) FROM GulnarLedgerEntry e WHERE e.entryType IN ('CHARGE','CANCELLATION')")
    BigDecimal calculateTotalRevenue();

    @Query("SELECT COALESCE(SUM(e.gulnarCost), 0) FROM GulnarLedgerEntry e WHERE e.entryType IN ('CHARGE','CANCELLATION')")
    BigDecimal calculateTotalCost();

    @Query("SELECT COALESCE(SUM(e.debit) - SUM(CASE WHEN e.entryType = 'CANCELLATION' THEN e.credit ELSE 0 END) - SUM(e.gulnarCost), 0) FROM GulnarLedgerEntry e WHERE e.entryType IN ('CHARGE','CANCELLATION')")
    BigDecimal calculateTotalGulnarProfit();
}
