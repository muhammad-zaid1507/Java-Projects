package com.travelpro.supplier.dto;

import com.travelpro.supplier.Supplier;

import java.time.Instant;

public record SupplierResponse(
        Long id,
        String name,
        String email,
        String phone,
        String type,
        String address,
        String notes,
        boolean active,
        Instant createdAt
) {
    public static SupplierResponse from(Supplier s) {
        return new SupplierResponse(
                s.getId(), s.getName(), s.getEmail(), s.getPhone(),
                s.getType().name(), s.getAddress(), s.getNotes(), s.isActive(), s.getCreatedAt());
    }
}
