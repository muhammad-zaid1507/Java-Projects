package com.hotel.hms.service;

import com.hotel.hms.entity.Agent;
import com.hotel.hms.entity.RoomPurchase;
import com.hotel.hms.entity.RoomType;
import com.hotel.hms.entity.RoomType.Category;
import com.hotel.hms.entity.Vendor;
import com.hotel.hms.entity.VendorLedgerEntry;
import com.hotel.hms.repository.AgentRepository;
import com.hotel.hms.repository.RoomPurchaseRepository;
import com.hotel.hms.repository.RoomTypeRepository;
import com.hotel.hms.repository.VendorLedgerEntryRepository;
import com.hotel.hms.repository.VendorRepository;
import com.hotel.hms.service.GulnarLedgerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class VendorService {

    private final VendorRepository vendorRepository;
    private final RoomPurchaseRepository roomPurchaseRepository;
    private final VendorLedgerEntryRepository ledgerRepo;
    private final RoomTypeRepository roomTypeRepository;
    private final AgentRepository agentRepository;
    private final GulnarLedgerService gulnarLedgerService;

    public VendorService(VendorRepository vendorRepository,
                         RoomPurchaseRepository roomPurchaseRepository,
                         VendorLedgerEntryRepository ledgerRepo,
                         RoomTypeRepository roomTypeRepository,
                         AgentRepository agentRepository,
                         GulnarLedgerService gulnarLedgerService) {
        this.vendorRepository = vendorRepository;
        this.roomPurchaseRepository = roomPurchaseRepository;
        this.ledgerRepo = ledgerRepo;
        this.roomTypeRepository = roomTypeRepository;
        this.agentRepository = agentRepository;
        this.gulnarLedgerService = gulnarLedgerService;
    }

    public List<Vendor> getAllVendors() {
        return vendorRepository.findAllByOrderByNameAsc();
    }

    public Vendor getVendor(Long id) {
        return vendorRepository.findById(id).orElseThrow();
    }

    public Vendor saveVendor(Vendor vendor) {
        return vendorRepository.save(vendor);
    }

    /** Record a room purchase from vendor — adds to inventory & posts to vendor ledger */
    public RoomPurchase addRoomPurchase(Long vendorId, LocalDate fromDate, LocalDate toDate,
                                        int noOfRooms, BigDecimal costPerRoomPerNight,
                                        Long roomTypeId, String notes) {
        Vendor vendor = vendorRepository.findById(vendorId).orElseThrow();

        RoomPurchase purchase = new RoomPurchase();
        purchase.setVendor(vendor);
        purchase.setFromDate(fromDate);
        purchase.setToDate(toDate);
        purchase.setNoOfRooms(noOfRooms);
        purchase.setCostPerRoomPerNight(costPerRoomPerNight);
        purchase.setNotes(notes);
        if (roomTypeId != null) {
            roomTypeRepository.findById(roomTypeId).ifPresent(purchase::setRoomType);
        }
        RoomPurchase saved = roomPurchaseRepository.save(purchase);

        String roomTypeName = saved.getRoomType() != null ? saved.getRoomType().getName() : "Room";
        VendorLedgerEntry entry = new VendorLedgerEntry();
        entry.setVendor(vendor);
        entry.setRoomPurchase(saved);
        entry.setEntryType(VendorLedgerEntry.EntryType.PURCHASE);
        entry.setDebit(saved.getTotalCost());
        entry.setEntryDate(fromDate);
        entry.setDescription(roomTypeName + " Purchase: " + noOfRooms + " rooms × SAR " + costPerRoomPerNight
            + "/room/night | " + fromDate + " → " + toDate);
        saveEntry(entry);

        return saved;
    }

    public List<RoomType> getAllRoomTypes() {
        return roomTypeRepository.findAllByOrderByDisplayOrderAsc();
    }

    /** Delete a room purchase — cleanly removes ledger entry and recalculates balance */
    public void deleteRoomPurchase(Long purchaseId) {
        RoomPurchase purchase = roomPurchaseRepository.findById(purchaseId).orElseThrow();
        Vendor vendor = purchase.getVendor();

        // Step 1: Null out FK on ledger entry so MySQL allows deletion
        ledgerRepo.findByRoomPurchaseId(purchaseId).ifPresent(e -> {
            e.setRoomPurchase(null);
            ledgerRepo.save(e);
        });
        ledgerRepo.flush();

        // Step 2: Delete the room purchase record
        roomPurchaseRepository.deleteById(purchaseId);
        roomPurchaseRepository.flush();

        // Step 3: Delete all PURCHASE ledger entries for this vendor that have no FK (orphaned)
        ledgerRepo.findByVendorOrderByEntryDateAscIdAsc(vendor).stream()
            .filter(e -> e.getEntryType() == VendorLedgerEntry.EntryType.PURCHASE
                      && e.getRoomPurchase() == null)
            .forEach(ledgerRepo::delete);
        ledgerRepo.flush();

        // Step 4: Recalculate vendor balance
        recalculateVendorBalances(vendor);
    }

    public void recordPayment(Long vendorId, BigDecimal amount, LocalDate date, String notes, Long agentId) {
        Vendor vendor = vendorRepository.findById(vendorId).orElseThrow();
        Agent agent = agentId != null ? agentRepository.findById(agentId).orElse(null) : null;

        VendorLedgerEntry entry = new VendorLedgerEntry();
        entry.setVendor(vendor);
        entry.setAgent(agent);
        entry.setEntryType(VendorLedgerEntry.EntryType.PAYMENT);
        entry.setCredit(amount);
        entry.setEntryDate(date);
        String desc = (notes != null && !notes.isBlank() ? notes : "Payment to vendor: " + vendor.getName())
            + (agent != null ? " [by " + agent.getName() + "]" : "");
        entry.setDescription(desc);
        saveEntry(entry);

        // Also credit the Gulnar ledger for the paying agent
        if (agent != null) {
            String gulnarDesc = "Vendor payment to " + vendor.getName() + (notes != null && !notes.isBlank() ? " — " + notes : "");
            gulnarLedgerService.recordPayment(agentId, amount, date, gulnarDesc);
        }
    }

    public void deletePayment(Long entryId) {
        VendorLedgerEntry payment = ledgerRepo.findById(entryId).orElseThrow();
        if (payment.getEntryType() != VendorLedgerEntry.EntryType.PAYMENT) return;

        Vendor vendor = payment.getVendor();
        Agent agent = payment.getAgent();
        BigDecimal amount = payment.getCredit();
        LocalDate date = payment.getEntryDate();

        // Delete the vendor ledger entry and recalculate vendor running balances
        ledgerRepo.delete(payment);
        ledgerRepo.flush();
        recalculateVendorBalances(vendor);

        // Delete matching Gulnar ledger entry and recalculate agent balances
        if (agent != null) {
            gulnarLedgerService.deleteVendorPaymentEntry(agent, amount, date);
        }
    }

    private void recalculateVendorBalances(Vendor vendor) {
        List<VendorLedgerEntry> entries = ledgerRepo.findByVendorOrderByEntryDateAscIdAsc(vendor);
        BigDecimal running = BigDecimal.ZERO;
        for (VendorLedgerEntry e : entries) {
            running = running.add(e.getDebit()).subtract(e.getCredit());
            e.setRunningBalance(running);
            ledgerRepo.save(e);
        }
        vendor.setBalance(running);
        vendorRepository.save(vendor);
    }

    private void saveEntry(VendorLedgerEntry entry) {
        BigDecimal balance = ledgerRepo.calculateBalance(entry.getVendor());
        BigDecimal newBalance = balance.add(entry.getDebit()).subtract(entry.getCredit());
        entry.setRunningBalance(newBalance);
        ledgerRepo.save(entry);
        entry.getVendor().setBalance(newBalance);
        vendorRepository.save(entry.getVendor());
    }

    public List<VendorLedgerEntry> getLedger(Vendor vendor) {
        return ledgerRepo.findByVendorOrderByEntryDateAscIdAsc(vendor);
    }

    public List<RoomPurchase> getPurchasesByVendor(Vendor vendor) {
        return roomPurchaseRepository.findByVendorOrderByFromDateDesc(vendor);
    }

    public List<RoomPurchase> getAllPurchases() {
        return roomPurchaseRepository.findAllByOrderByFromDateDesc();
    }

    /** Extra rooms available on a given date from all vendor purchases */
    public int extraRoomsOnDate(LocalDate date) {
        return roomPurchaseRepository.findCoveringDate(date)
            .stream().mapToInt(RoomPurchase::getNoOfRooms).sum();
    }

    /** Extra STANDARD (quad pool) rooms from vendors per day */
    public int[] extraStandardRoomsPerDay(LocalDate monthStart, int daysInMonth) {
        LocalDate monthEnd = monthStart.withDayOfMonth(daysInMonth).plusDays(1);
        List<RoomPurchase> purchases = roomPurchaseRepository.findOverlapping(monthStart, monthEnd);
        int[] extra = new int[daysInMonth + 1];
        for (RoomPurchase rp : purchases) {
            boolean isStandard = rp.getRoomType() == null ||
                rp.getRoomType().getCategory() == RoomType.Category.STANDARD;
            if (!isStandard) continue;
            for (int d = 1; d <= daysInMonth; d++) {
                if (rp.coversDate(monthStart.withDayOfMonth(d))) extra[d] += rp.getNoOfRooms();
            }
        }
        return extra;
    }

    /** Extra PREMIUM (suite) rooms from vendors per day */
    public int[] extraSuiteRoomsPerDay(LocalDate monthStart, int daysInMonth) {
        LocalDate monthEnd = monthStart.withDayOfMonth(daysInMonth).plusDays(1);
        List<RoomPurchase> purchases = roomPurchaseRepository.findOverlapping(monthStart, monthEnd);
        int[] extra = new int[daysInMonth + 1];
        for (RoomPurchase rp : purchases) {
            if (rp.getRoomType() == null ||
                rp.getRoomType().getCategory() != RoomType.Category.PREMIUM) continue;
            for (int d = 1; d <= daysInMonth; d++) {
                if (rp.coversDate(monthStart.withDayOfMonth(d))) extra[d] += rp.getNoOfRooms();
            }
        }
        return extra;
    }

    /** Extra rooms overlapping a date range per day (for inventory grid) — kept for compatibility */
    public int[] extraRoomsPerDay(LocalDate monthStart, int daysInMonth) {
        LocalDate monthEnd = monthStart.withDayOfMonth(daysInMonth).plusDays(1);
        List<RoomPurchase> purchases = roomPurchaseRepository.findOverlapping(monthStart, monthEnd);
        int[] extra = new int[daysInMonth + 1];
        for (RoomPurchase rp : purchases) {
            for (int d = 1; d <= daysInMonth; d++) {
                LocalDate day = monthStart.withDayOfMonth(d);
                if (rp.coversDate(day)) extra[d] += rp.getNoOfRooms();
            }
        }
        return extra;
    }

    public BigDecimal getTotalVendorCost() {
        return ledgerRepo.totalPurchaseCost();
    }

    public BigDecimal getBalance(Vendor vendor) {
        return ledgerRepo.calculateBalance(vendor);
    }
}
