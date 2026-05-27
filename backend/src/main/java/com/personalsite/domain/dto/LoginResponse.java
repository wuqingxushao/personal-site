package com.personalsite.domain.dto;

public record LoginResponse(
        String token,
        String tokenType,
        long expiresInMinutes,
        String username,
        String role
) {
}
