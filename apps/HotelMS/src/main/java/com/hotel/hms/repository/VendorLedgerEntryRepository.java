package com.hotel.hms.repository;

import com.hotel.hms.entity.Vendor;
import com.hotel.hms.entity.VendorLedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;

public interface VendorLedgerEntryRepository extends JpaRepository<VendorLedgerEntry, Long> {

    List<VendorLedgerEntry> findByVendorOrderByEntryDateAscIdAsc(Vendor vendor);

    java.util.Optional<VendorLedgerEntry> findByRoomPurchaseId(Long roomPurchaseId);

    @Query("SELECT COALESCE(SUM(e.debit) - SUM(e.credit), 0) FROM VendorLedgerEntry e WHERE e.vendor = :vendor")
    BigDecimal calculateBalance(Vendor vendor);

    @Query("SELECT COALESCE(SUM(e.debit), 0) FROM VendorLedgerEntry e WHERE e.entryType = 'PURCHASE'")
    BigDecimal totalPurchaseCost();
}
