package com.personalsite.domain.dto;

import java.util.List;
import java.util.Map;

public record ProjectDto(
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
        Map<String, String> links
) {
}
