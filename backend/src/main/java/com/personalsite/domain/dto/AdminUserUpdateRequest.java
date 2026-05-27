package com.personalsite.domain.dto;

public record AdminUserUpdateRequest(
        String password,
        String role
) {
}
