package org.example.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Ticket {

    public enum ServiceType {
        TICKET, VISA, HOTEL, OTHER
    }

    private int ticketId;
    private ServiceType serviceType;
    private String passengerName;
    private String sector; // used as general "description" for non-ticket types
    private String exoNumber;
    private LocalDate ticketDate;
    private Party vendor;
    private Party customer;
    private BigDecimal purchasePrice;
    private BigDecimal salePrice;
    private BigDecimal profit;

    public Ticket(ServiceType serviceType, String passengerName, String sector, String exoNumber, LocalDate ticketDate,
                  Party vendor, Party customer, BigDecimal purchasePrice, BigDecimal salePrice) {
        this.serviceType = serviceType;
        this.passengerName = passengerName;
        this.sector = sector;
        this.exoNumber = exoNumber;
        this.ticketDate = ticketDate;
        this.vendor = vendor;
        this.customer = customer;
        this.purchasePrice = purchasePrice;
        this.salePrice = salePrice;
        this.profit = salePrice.subtract(purchasePrice);
    }

    public Ticket(int ticketId, ServiceType serviceType, String passengerName, String sector, String exoNumber, LocalDate ticketDate,
                  Party vendor, Party customer, BigDecimal purchasePrice, BigDecimal salePrice, BigDecimal profit) {
        this.ticketId = ticketId;
        this.serviceType = serviceType;
        this.passengerName = passengerName;
        this.sector = sector;
        this.exoNumber = exoNumber;
        this.ticketDate = ticketDate;
        this.vendor = vendor;
        this.customer = customer;
        this.purchasePrice = purchasePrice;
        this.salePrice = salePrice;
        this.profit = profit;
    }

    public int getTicketId() { return ticketId; }
    public void setTicketId(int ticketId) { this.ticketId = ticketId; }

    public ServiceType getServiceType() { return serviceType; }
    public void setServiceType(ServiceType serviceType) { this.serviceType = serviceType; }

    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }

    public String getExoNumber() { return exoNumber; }
    public void setExoNumber(String exoNumber) { this.exoNumber = exoNumber; }

    public LocalDate getTicketDate() { return ticketDate; }
    public void setTicketDate(LocalDate ticketDate) { this.ticketDate = ticketDate; }

    public Party getVendor() { return vendor; }
    public void setVendor(Party vendor) { this.vendor = vendor; }

    public Party getCustomer() { return customer; }
    public void setCustomer(Party customer) { this.customer = customer; }

    public BigDecimal getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(BigDecimal purchasePrice) { this.purchasePrice = purchasePrice; }

    public BigDecimal getSalePrice() { return salePrice; }
    public void setSalePrice(BigDecimal salePrice) { this.salePrice = salePrice; }

    public BigDecimal getProfit() { return profit; }

    @Override
    public String toString() {
        return serviceType + ": " + passengerName + " | Profit: " + profit;
    }
}