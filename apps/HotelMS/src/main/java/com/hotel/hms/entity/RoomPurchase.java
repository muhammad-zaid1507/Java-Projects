package com.hotel.hms.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "room_purchases")
public class RoomPurchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vendor_id")
    private Vendor vendor;

    @ManyToOne
    @JoinColumn(name = "room_type_id")
    private RoomType roomType;

    @Column(nullable = false)
    private LocalDate fromDate;

    @Column(nullable = false)
    private LocalDate toDate;

    @Column(nullable = false)
    private int noOfRooms;

    // Cost Gulnar pays to vendor per room per night
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal costPerRoomPerNight;

    private String notes;

    // Total cost = costPerRoomPerNight × noOfRooms × nights
    public BigDecimal getTotalCost() {
        long nights = ChronoUnit.DAYS.between(fromDate, toDate);
        return costPerRoomPerNight
            .multiply(BigDecimal.valueOf(noOfRooms))
            .multiply(BigDecimal.valueOf(nights));
    }

    public long getNights() {
        return ChronoUnit.DAYS.between(fromDate, toDate);
    }

    // Does this purchase cover a given date?
    public boolean coversDate(LocalDate date) {
        return !date.isBefore(fromDate) && date.isBefore(toDate);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Vendor getVendor() { return vendor; }
    public void setVendor(Vendor vendor) { this.vendor = vendor; }
    public LocalDate getFromDate() { return fromDate; }
    public void setFromDate(LocalDate fromDate) { this.fromDate = fromDate; }
    public LocalDate getToDate() { return toDate; }
    public void setToDate(LocalDate toDate) { this.toDate = toDate; }
    public int getNoOfRooms() { return noOfRooms; }
    public void setNoOfRooms(int noOfRooms) { this.noOfRooms = noOfRooms; }
    public BigDecimal getCostPerRoomPerNight() { return costPerRoomPerNight; }
    public void setCostPerRoomPerNight(BigDecimal costPerRoomPerNight) { this.costPerRoomPerNight = costPerRoomPerNight; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public RoomType getRoomType() { return roomType; }
    public void setRoomType(RoomType roomType) { this.roomType = roomType; }
}
