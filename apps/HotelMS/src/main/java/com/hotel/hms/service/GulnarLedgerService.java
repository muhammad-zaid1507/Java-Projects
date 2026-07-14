package com.hotel.hms.service;

import com.hotel.hms.entity.Agent;
import com.hotel.hms.entity.Booking;
import com.hotel.hms.entity.GulnarLedgerEntry;
import com.hotel.hms.repository.AgentRepository;
import com.hotel.hms.repository.GulnarLedgerEntryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class GulnarLedgerService {

    private final GulnarLedgerEntryRepository repo;
    private final AgentRepository agentRepository;

    @Value("${gulnar.room.cost:362}")
    private BigDecimal gulnarRoomCost;

    public GulnarLedgerService(GulnarLedgerEntryRepository repo, AgentRepository agentRepository) {
        this.repo = repo;
        this.agentRepository = agentRepository;
    }

    public BigDecimal getGulnarRoomCost() { return gulnarRoomCost; }

    /** Called automatically when a booking is created */
    public void postBookingCharge(Booking booking) {
        BigDecimal saleAmount = booking.getSaleAmount() != null ? booking.getSaleAmount() : BigDecimal.ZERO;
        BigDecimal cost = gulnarRoomCost
            .multiply(BigDecimal.valueOf(booking.getNoOfRooms()))
            .multiply(BigDecimal.valueOf(booking.getNights()));

        GulnarLedgerEntry entry = new GulnarLedgerEntry();
        entry.setAgent(booking.getAgent());
        entry.setBooking(booking);
        entry.setEntryType(GulnarLedgerEntry.EntryType.CHARGE);
        entry.setDebit(saleAmount);
        entry.setGulnarCost(cost);
        entry.setEntryDate(booking.getCreatedDate());
        entry.setDescription("Booking: " + booking.getVoucherNo()
            + " | " + booking.getRoomType().getName()
            + " ×" + booking.getNoOfRooms()
            + " | " + booking.getCheckIn() + " → " + booking.getCheckOut());
        entry.setReference(booking.getVoucherNo());
        saveEntry(entry);
    }

    /** Called when a booking is edited — updates the CHARGE entry in place */
    public void updateBookingCharge(Booking booking) {
        repo.findChargeByBookingId(booking.getId()).ifPresent(charge -> {
            Agent oldAgent = charge.getAgent();
            BigDecimal saleAmount = booking.getSaleAmount() != null ? booking.getSaleAmount() : BigDecimal.ZERO;
            BigDecimal cost = gulnarRoomCost
                .multiply(BigDecimal.valueOf(booking.getNoOfRooms()))
                .multiply(BigDecimal.valueOf(booking.getNights()));
            charge.setAgent(booking.getAgent());
            charge.setDebit(saleAmount);
            charge.setGulnarCost(cost);
            charge.setDescription("Booking: " + booking.getVoucherNo()
                + " | " + booking.getRoomType().getName()
                + " ×" + booking.getNoOfRooms()
                + " | " + booking.getCheckIn() + " → " + booking.getCheckOut());
            repo.save(charge);
            // Recalculate old agent's balance if agent was changed
            if (!oldAgent.getId().equals(booking.getAgent().getId())) {
                recalculateAgentBalances(oldAgent);
            }
        });
        recalculateAgentBalances(booking.getAgent());
    }

    private void recalculateAgentBalances(Agent agent) {
        List<GulnarLedgerEntry> entries = repo.findByAgentOrderByEntryDateAscIdAsc(agent);
        BigDecimal running = BigDecimal.ZERO;
        for (GulnarLedgerEntry e : entries) {
            running = running.add(e.getDebit()).subtract(e.getCredit());
            e.setRunningBalance(running);
            repo.save(e);
        }
        agent.setGulnarBalance(running);
        agentRepository.save(agent);
    }

    /** Called when a booking is cancelled */
    public void postCancellation(Booking booking) {
        BigDecimal saleAmount = booking.getSaleAmount() != null ? booking.getSaleAmount() : BigDecimal.ZERO;
        BigDecimal cost = gulnarRoomCost
            .multiply(BigDecimal.valueOf(booking.getNoOfRooms()))
            .multiply(BigDecimal.valueOf(booking.getNights()));

        GulnarLedgerEntry entry = new GulnarLedgerEntry();
        entry.setAgent(booking.getAgent());
        entry.setBooking(booking);
        entry.setEntryType(GulnarLedgerEntry.EntryType.CANCELLATION);
        entry.setCredit(saleAmount);
        entry.setGulnarCost(cost.negate());
        entry.setEntryDate(LocalDate.now());
        entry.setDescription("Cancelled: " + booking.getVoucherNo());
        entry.setReference(booking.getVoucherNo());
        saveEntry(entry);
    }

    /** Record payment from a main agent to Gulnar */
    public void recordPayment(Long agentId, BigDecimal amount, LocalDate date, String notes) {
        Agent agent = agentRepository.findById(agentId).orElseThrow();
        GulnarLedgerEntry entry = new GulnarLedgerEntry();
        entry.setAgent(agent);
        entry.setEntryType(GulnarLedgerEntry.EntryType.PAYMENT);
        entry.setCredit(amount);
        entry.setEntryDate(date);
        entry.setDescription(notes != null && !notes.isBlank() ? notes : "Payment to Gulnar");
        saveEntry(entry);
    }

    /** Delete the Gulnar PAYMENT entry created when agent paid a vendor, then recalculate balances */
    public void deleteVendorPaymentEntry(Agent agent, BigDecimal amount, LocalDate date) {
        List<GulnarLedgerEntry> matches = repo.findVendorPaymentEntry(agent, amount, date, "Vendor payment");
        if (!matches.isEmpty()) {
            repo.delete(matches.get(0));
            repo.flush();
        }
        recalculateAgentBalances(agent);
    }

    private void saveEntry(GulnarLedgerEntry entry) {
        BigDecimal balance = repo.calculateBalance(entry.getAgent());
        BigDecimal newBalance = balance.add(entry.getDebit()).subtract(entry.getCredit());
        entry.setRunningBalance(newBalance);
        repo.save(entry);
        entry.getAgent().setGulnarBalance(newBalance);
        agentRepository.save(entry.getAgent());
    }

    public List<GulnarLedgerEntry> findByAgent(Agent agent) {
        return repo.findByAgentOrderByEntryDateAscIdAsc(agent);
    }

    public List<GulnarLedgerEntry> findAll() {
        return repo.findAllByOrderByEntryDateAscIdAsc();
    }

    public BigDecimal getBalance(Agent agent) {
        return repo.calculateBalance(agent);
    }

    public BigDecimal getTotalRevenue() { return repo.calculateTotalRevenue(); }
    public BigDecimal getTotalCost()    { return repo.calculateTotalCost(); }
    public BigDecimal getTotalProfit()  { return repo.calculateTotalGulnarProfit(); }
}
