package com.hotel.hms.entity;

import com.hotel.hms.entity.Agent;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "vendor_ledger_entries")
public class VendorLedgerEntry {

    public enum EntryType { PURCHASE, PAYMENT, ADJUSTMENT }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vendor_id")
    private Vendor vendor;

    @ManyToOne
    @JoinColumn(name = "room_purchase_id")
    private RoomPurchase roomPurchase;

    @ManyToOne
    @JoinColumn(name = "agent_id")
    private Agent agent;

    @Enumerated(EnumType.STRING)
    private EntryType entryType;

    @Column(precision = 12, scale = 2)
    private BigDecimal debit = BigDecimal.ZERO;   // what Gulnar owes vendor

    @Column(precision = 12, scale = 2)
    private BigDecimal credit = BigDecimal.ZERO;  // payment made to vendor

    @Column(precision = 12, scale = 2)
    private BigDecimal runningBalance = BigDecimal.ZERO;

    private LocalDate entryDate;
    private String description;
    private String reference;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Vendor getVendor() { return vendor; }
    public void setVendor(Vendor vendor) { this.vendor = vendor; }
    public RoomPurchase getRoomPurchase() { return roomPurchase; }
    public void setRoomPurchase(RoomPurchase roomPurchase) { this.roomPurchase = roomPurchase; }
    public EntryType getEntryType() { return entryType; }
    public void setEntryType(EntryType entryType) { this.entryType = entryType; }
    public BigDecimal getDebit() { return debit != null ? debit : BigDecimal.ZERO; }
    public void setDebit(BigDecimal debit) { this.debit = debit; }
    public BigDecimal getCredit() { return credit != null ? credit : BigDecimal.ZERO; }
    public void setCredit(BigDecimal credit) { this.credit = credit; }
    public BigDecimal getRunningBalance() { return runningBalance != null ? runningBalance : BigDecimal.ZERO; }
    public void setRunningBalance(BigDecimal runningBalance) { this.runningBalance = runningBalance; }
    public LocalDate getEntryDate() { return entryDate; }
    public void setEntryDate(LocalDate entryDate) { this.entryDate = entryDate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public Agent getAgent() { return agent; }
    public void setAgent(Agent agent) { this.agent = agent; }
}
