package com.travelpro.supplier.dto;

import com.travelpro.supplier.Supplier;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record SupplierRequest(
        @NotBlank String name,
        @Email String email,
        String phone,
        Supplier.SupplierType type,
        String address,
        String notes
) {
}
