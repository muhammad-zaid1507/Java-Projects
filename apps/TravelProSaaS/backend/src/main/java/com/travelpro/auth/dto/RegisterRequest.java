package com.travelpro.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Signs up a brand-new agency together with its first OWNER user. */
public record RegisterRequest(
        @NotBlank String agencyName,
        @NotBlank String ownerFullName,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, message = "Password must be at least 8 characters") String password,
        @Size(min = 3, max = 3) String baseCurrency
) {
}
