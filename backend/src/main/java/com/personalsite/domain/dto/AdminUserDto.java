package com.personalsite.domain.dto;

import java.time.LocalDateTime;

public record AdminUserDto(
        Long id,
        String username,
        String role,
        LocalDateTime createdAt,
        boolean currentUser
) {
}
