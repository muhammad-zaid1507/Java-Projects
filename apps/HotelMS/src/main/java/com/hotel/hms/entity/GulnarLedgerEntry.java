package com.hotel.hms.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "gulnar_ledger_entries")
public class GulnarLedgerEntry {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EntryType entryType;

    /** What agent owes Gulnar (sale amount of booking) */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal debit = BigDecimal.ZERO;

    /** What agent paid Gulnar */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal credit = BigDecimal.ZERO;

    /** Running balance of agent with Gulnar */
    @Column(precision = 12, scale = 2)
    private BigDecimal runningBalance = BigDecimal.ZERO;

    /** Gulnar's actual cost for this entry (purchasePrice × totalNights) */
    @Column(precision = 12, scale = 2)
    private BigDecimal gulnarCost = BigDecimal.ZERO;

    @Column(nullable = false)
    private LocalDate entryDate = LocalDate.now();

    private String description;
    private String reference;

    public enum EntryType { CHARGE, PAYMENT, ADJUSTMENT, CANCELLATION }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Agent getAgent() { return agent; }
    public void setAgent(Agent agent) { this.agent = agent; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public EntryType getEntryType() { return entryType; }
    public void setEntryType(EntryType entryType) { this.entryType = entryType; }
    public BigDecimal getDebit() { return debit; }
    public void setDebit(BigDecimal debit) { this.debit = debit; }
    public BigDecimal getCredit() { return credit; }
    public void setCredit(BigDecimal credit) { this.credit = credit; }
    public BigDecimal getRunningBalance() { return runningBalance; }
    public void setRunningBalance(BigDecimal runningBalance) { this.runningBalance = runningBalance; }
    public BigDecimal getGulnarCost() { return gulnarCost; }
    public void setGulnarCost(BigDecimal gulnarCost) { this.gulnarCost = gulnarCost; }
    public LocalDate getEntryDate() { return entryDate; }
    public void setEntryDate(LocalDate entryDate) { this.entryDate = entryDate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    /** Gulnar profit/loss on this entry = debit (what sold at) - gulnarCost (362 × nights) */
    public BigDecimal getGulnarProfit() {
        BigDecimal d = debit != null ? debit : BigDecimal.ZERO;
        BigDecimal c = gulnarCost != null ? gulnarCost : BigDecimal.ZERO;
        return d.subtract(c);
    }
}
