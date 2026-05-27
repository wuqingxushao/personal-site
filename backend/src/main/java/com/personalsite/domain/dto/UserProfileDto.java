package com.personalsite.domain.dto;

import java.time.LocalDateTime;

public record UserProfileDto(
        Long id,
        String username,
        String role,
        LocalDateTime createdAt
) {
}
