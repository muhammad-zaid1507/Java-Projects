package com.travelpro.customer.dto;

import com.travelpro.customer.Customer;

import java.time.Instant;

public record CustomerResponse(
        Long id,
        String name,
        String email,
        String phone,
        String type,
        String documentNumber,
        String address,
        String notes,
        boolean active,
        Instant createdAt
) {
    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(
                c.getId(), c.getName(), c.getEmail(), c.getPhone(),
                c.getType().name(), c.getDocumentNumber(), c.getAddress(),
                c.getNotes(), c.isActive(), c.getCreatedAt());
    }
}
