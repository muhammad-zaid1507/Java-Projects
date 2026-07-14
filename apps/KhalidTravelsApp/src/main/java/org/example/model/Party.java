package org.example.model;

import java.math.BigDecimal;

public class Party {

    private int partyId;
    private String name;
    private String contact;
    private BigDecimal payableBalance;
    private BigDecimal receivableBalance;

    // Constructor used when creating a brand-new Party (not yet in the database)
    public Party(String name, String contact) {
        this.name = name;
        this.contact = contact;
        this.payableBalance = BigDecimal.ZERO;
        this.receivableBalance = BigDecimal.ZERO;
    }

    // Constructor used when loading an EXISTING Party from the database
    public Party(int partyId, String name, String contact, BigDecimal payableBalance, BigDecimal receivableBalance) {
        this.partyId = partyId;
        this.name = name;
        this.contact = contact;
        this.payableBalance = payableBalance;
        this.receivableBalance = receivableBalance;
    }

    // Getters and setters
    public int getPartyId() {
        return partyId;
    }

    public void setPartyId(int partyId) {
        this.partyId = partyId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public BigDecimal getPayableBalance() {
        return payableBalance;
    }

    public void setPayableBalance(BigDecimal payableBalance) {
        this.payableBalance = payableBalance;
    }

    public BigDecimal getReceivableBalance() {
        return receivableBalance;
    }

    public void setReceivableBalance(BigDecimal receivableBalance) {
        this.receivableBalance = receivableBalance;
    }

    @Override
    public String toString() {
        return name + " (Payable: " + payableBalance + ", Receivable: " + receivableBalance + ")";
    }
}