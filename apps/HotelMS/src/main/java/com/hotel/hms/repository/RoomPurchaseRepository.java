package com.hotel.hms.repository;

import com.hotel.hms.entity.RoomPurchase;
import com.hotel.hms.entity.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;

public interface RoomPurchaseRepository extends JpaRepository<RoomPurchase, Long> {

    List<RoomPurchase> findByVendorOrderByFromDateDesc(Vendor vendor);

    List<RoomPurchase> findAllByOrderByFromDateDesc();

    // All purchases that overlap with a given date range (for inventory)
    @Query("SELECT rp FROM RoomPurchase rp WHERE rp.fromDate < :toDate AND rp.toDate > :fromDate")
    List<RoomPurchase> findOverlapping(LocalDate fromDate, LocalDate toDate);

    // All purchases covering a specific date
    @Query("SELECT rp FROM RoomPurchase rp WHERE rp.fromDate <= :date AND rp.toDate > :date")
    List<RoomPurchase> findCoveringDate(LocalDate date);
}
