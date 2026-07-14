package com.travelpro.security;

/**
 * The authenticated user's identity, extracted from the JWT and placed in the
 * Spring Security context. Available to controllers via @AuthenticationPrincipal.
 */
public record AuthPrincipal(Long userId, Long tenantId, String email, String role) {
}
