package com.hotel.hms.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "bookings")
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String voucherNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    /** The actual person(s) staying — may differ from the customer (ledger holder) */
    private String guestName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_type_id", nullable = false)
    private RoomType roomType;

    @Column(nullable = false)
    private LocalDate checkIn;

    @Column(nullable = false)
    private LocalDate checkOut;

    private int nights;
    private int noOfRooms;
    private int totalNights;

    /** Purchase price per room per night (from room type settings) */
    @Column(precision = 12, scale = 2)
    private BigDecimal purchasePricePerNight = BigDecimal.ZERO;

    /** Sale price per room per night (what you charge the agent — set per booking) */
    @Column(precision = 12, scale = 2)
    private BigDecimal salePricePerNight = BigDecimal.ZERO;

    /** Total purchase cost = purchasePricePerNight × totalNights */
    @Column(precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /** Total sale amount = salePricePerNight × totalNights (what agent owes) */
    @Column(precision = 12, scale = 2)
    private BigDecimal saleAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    private Status status = Status.CONFIRMED;

    private String notes;

    /** Actual room numbers assigned after check-in, e.g. "101, 102, 205" */
    private String roomNumbers;

    @Column(nullable = false, updatable = false)
    private LocalDate createdDate = LocalDate.now();

    public enum Status { CONFIRMED, CANCELLED, CHECKED_OUT }

    @PrePersist
    @PreUpdate
    public void calculate() {
        if (checkIn != null && checkOut != null) {
            this.nights = (int) (checkOut.toEpochDay() - checkIn.toEpochDay());
        }
        this.totalNights = this.nights * (this.noOfRooms > 0 ? this.noOfRooms : 1);
        if (roomType != null && purchasePricePerNight.compareTo(BigDecimal.ZERO) == 0) {
            this.purchasePricePerNight = roomType.getPricePerNight();
        }
        this.totalAmount = purchasePricePerNight.multiply(BigDecimal.valueOf(totalNights));
        this.saleAmount = salePricePerNight.multiply(BigDecimal.valueOf(totalNights));
    }

    public BigDecimal getProfit() {
        BigDecimal s = saleAmount != null ? saleAmount : BigDecimal.ZERO;
        BigDecimal t = totalAmount != null ? totalAmount : BigDecimal.ZERO;
        return s.subtract(t);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getVoucherNo() { return voucherNo; }
    public void setVoucherNo(String voucherNo) { this.voucherNo = voucherNo; }
    public Agent getAgent() { return agent; }
    public void setAgent(Agent agent) { this.agent = agent; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }
    public RoomType getRoomType() { return roomType; }
    public void setRoomType(RoomType roomType) { this.roomType = roomType; }
    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }
    public int getNights() { return nights; }
    public void setNights(int nights) { this.nights = nights; }
    public int getNoOfRooms() { return noOfRooms; }
    public void setNoOfRooms(int noOfRooms) { this.noOfRooms = noOfRooms; }
    public int getTotalNights() { return totalNights; }
    public void setTotalNights(int totalNights) { this.totalNights = totalNights; }
    public BigDecimal getPurchasePricePerNight() { return purchasePricePerNight; }
    public void setPurchasePricePerNight(BigDecimal purchasePricePerNight) { this.purchasePricePerNight = purchasePricePerNight; }
    public BigDecimal getSalePricePerNight() { return salePricePerNight; }
    public void setSalePricePerNight(BigDecimal salePricePerNight) { this.salePricePerNight = salePricePerNight; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public BigDecimal getSaleAmount() { return saleAmount; }
    public void setSaleAmount(BigDecimal saleAmount) { this.saleAmount = saleAmount; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getRoomNumbers() { return roomNumbers; }
    public void setRoomNumbers(String roomNumbers) { this.roomNumbers = roomNumbers; }
    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }
}
