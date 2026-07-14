package com.hotel.hms.repository;

import com.hotel.hms.entity.Agent;
import com.hotel.hms.entity.Booking;
import com.hotel.hms.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByVoucherNo(String voucherNo);
    List<Booking> findByAgentOrderByCheckInDesc(Agent agent);
    List<Booking> findByCustomerOrderByCheckInDesc(Customer customer);

    @Query("SELECT b FROM Booking b WHERE b.agent = :agent AND b.status = 'CONFIRMED' ORDER BY b.checkIn DESC")
    List<Booking> findActiveByAgent(Agent agent);

    @Query("SELECT b FROM Booking b WHERE b.checkIn <= :date AND b.checkOut > :date AND b.status = 'CONFIRMED'")
    List<Booking> findOccupiedOnDate(LocalDate date);

    @Query("SELECT b FROM Booking b WHERE " +
           "(b.checkIn >= :startDate AND b.checkIn < :endDate) OR " +
           "(b.checkOut > :startDate AND b.checkOut <= :endDate) OR " +
           "(b.checkIn <= :startDate AND b.checkOut >= :endDate)")
    List<Booking> findBookingsInRange(LocalDate startDate, LocalDate endDate);

    @Query("SELECT b FROM Booking b WHERE b.agent = :agent AND " +
           "((b.checkIn >= :startDate AND b.checkIn < :endDate) OR " +
           "(b.checkOut > :startDate AND b.checkOut <= :endDate) OR " +
           "(b.checkIn <= :startDate AND b.checkOut >= :endDate))")
    List<Booking> findByAgentInRange(Agent agent, LocalDate startDate, LocalDate endDate);

    @Query("SELECT b FROM Booking b WHERE b.checkIn = :date AND b.status <> 'CANCELLED' ORDER BY b.checkIn")
    List<Booking> findCheckInsOnDate(LocalDate date);

    @Query("SELECT b FROM Booking b WHERE b.checkOut = :date AND b.status <> 'CANCELLED' ORDER BY b.checkOut")
    List<Booking> findCheckOutsOnDate(LocalDate date);

    @Query("SELECT b FROM Booking b ORDER BY b.createdDate DESC, b.id DESC")
    List<Booking> findAllOrderByCreatedDateDesc();

    @Query(value = "SELECT MAX(CAST(SUBSTRING(voucher_no, 5) AS UNSIGNED)) FROM bookings WHERE voucher_no LIKE :yearPrefix", nativeQuery = true)
    Integer findMaxVoucherNumberForYear(@org.springframework.data.repository.query.Param("yearPrefix") String yearPrefix);

    @Query("SELECT b FROM Booking b WHERE " +
           "(:search IS NULL OR LOWER(b.voucherNo) LIKE LOWER(CONCAT('%',:search,'%')) " +
           " OR LOWER(b.customer.name) LIKE LOWER(CONCAT('%',:search,'%')) " +
           " OR LOWER(b.guestName) LIKE LOWER(CONCAT('%',:search,'%'))) " +
           "AND (:agentId IS NULL OR b.agent.id = :agentId) " +
           "AND (:status IS NULL OR b.status = :status) " +
           "AND (:fromDate IS NULL OR b.checkIn >= :fromDate) " +
           "AND (:toDate IS NULL OR b.checkIn <= :toDate) " +
           "ORDER BY b.createdDate DESC, b.id DESC")
    List<Booking> search(
        @org.springframework.data.repository.query.Param("search") String search,
        @org.springframework.data.repository.query.Param("agentId") Long agentId,
        @org.springframework.data.repository.query.Param("status") Booking.Status status,
        @org.springframework.data.repository.query.Param("fromDate") LocalDate fromDate,
        @org.springframework.data.repository.query.Param("toDate") LocalDate toDate);

    @Query("SELECT SUM(b.saleAmount) FROM Booking b WHERE b.status <> 'CANCELLED' AND b.checkIn >= :from AND b.checkIn <= :to")
    java.math.BigDecimal sumRevenueInRange(LocalDate from, LocalDate to);

    @Modifying
    @Query("UPDATE Booking b SET b.status = com.hotel.hms.entity.Booking.Status.CHECKED_OUT WHERE b.status = com.hotel.hms.entity.Booking.Status.CONFIRMED AND b.checkOut < :today")
    int bulkUpdateCheckedOut(@org.springframework.data.repository.query.Param("today") LocalDate today);
}
