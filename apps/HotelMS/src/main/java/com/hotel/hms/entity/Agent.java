package com.hotel.hms.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "agents")
public class Agent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String phone;
    private String email;
    private String notes;

    /** How much this agent owes Gulnar */
    @Column(precision = 12, scale = 2)
    private BigDecimal gulnarBalance = BigDecimal.ZERO;

    @OneToMany(mappedBy = "agent", cascade = CascadeType.ALL)
    private List<Customer> customers;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public BigDecimal getGulnarBalance() { return gulnarBalance != null ? gulnarBalance : BigDecimal.ZERO; }
    public void setGulnarBalance(BigDecimal gulnarBalance) { this.gulnarBalance = gulnarBalance; }
    public List<Customer> getCustomers() { return customers; }
    public void setCustomers(List<Customer> customers) { this.customers = customers; }
}
