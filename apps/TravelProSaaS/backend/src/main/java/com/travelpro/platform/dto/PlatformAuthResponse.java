package com.travelpro.platform.dto;

public record PlatformAuthResponse(
        String token,
        Long adminId,
        String fullName,
        String email
) {
}
