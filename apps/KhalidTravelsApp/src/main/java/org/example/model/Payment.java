package org.example.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Payment {

    public enum Direction {
        IN,   // money received from a customer
        OUT   // money paid to a vendor
    }

    private int paymentId;
    private Party party;
    private LocalDate paymentDate;
    private BigDecimal amount;
    private Direction direction;

    // Constructor for a brand-new payment (not yet saved to database)
    public Payment(Party party, LocalDate paymentDate, BigDecimal amount, Direction direction) {
        this.party = party;
        this.paymentDate = paymentDate;
        this.amount = amount;
        this.direction = direction;
    }

    // Constructor for loading an EXISTING payment from the database
    public Payment(int paymentId, Party party, LocalDate paymentDate, BigDecimal amount, Direction direction) {
        this.paymentId = paymentId;
        this.party = party;
        this.paymentDate = paymentDate;
        this.amount = amount;
        this.direction = direction;
    }

    // Getters and setters
    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public Party getParty() {
        return party;
    }

    public void setParty(Party party) {
        this.party = party;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    @Override
    public String toString() {
        return direction + " " + amount + " - " + party.getName() + " on " + paymentDate;
    }
}