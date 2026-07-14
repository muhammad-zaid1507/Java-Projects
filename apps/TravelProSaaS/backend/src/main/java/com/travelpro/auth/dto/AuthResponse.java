package com.travelpro.auth.dto;

/** Returned after successful register/login. */
public record AuthResponse(
        String token,
        Long userId,
        String fullName,
        String email,
        String role,
        Long tenantId,
        String agencyName,
        String baseCurrency
) {
}
