package com.personalsite.domain.dto;

import java.util.List;
import java.util.Map;

public record ProjectDetailDto(
        String slug,
        String type,
        String title,
        String summary,
        Integer year,
        String role,
        List<String> tags,
        boolean featured,
        int viewCount,
        String cover,
        Map<String, String> links,
        Map<String, Object> body
) {
}
