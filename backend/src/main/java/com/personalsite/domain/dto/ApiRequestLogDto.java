package com.personalsite.domain.dto;

import java.time.LocalDateTime;

public record ApiRequestLogDto(
        Long id,
        String method,
        String uri,
        String queryString,
        String requestHeaders,
        String requestBody,
        int responseStatus,
        String responseBody,
        String clientIp,
        String username,
        long durationMs,
        LocalDateTime createdAt
) {
}
