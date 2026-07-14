package com.travelpro.customer.dto;

import com.travelpro.customer.Customer;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Payload for creating or updating a customer. */
public record CustomerRequest(
        @NotBlank String name,
        @Email String email,
        String phone,
        Customer.CustomerType type,
        String documentNumber,
        String address,
        String notes
) {
}
