package com.personalsite.domain.dto;

import java.time.LocalDateTime;

public record MediaDto(
        Long id,
        String url,
        String altText,
        String mimeType,
        long fileSize,
        LocalDateTime createdAt,
        boolean inUse
) {
}
