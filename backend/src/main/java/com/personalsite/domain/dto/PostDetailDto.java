package com.personalsite.domain.dto;

import java.util.List;

public record PostDetailDto(
        String slug,
        String title,
        String excerpt,
        String date,
        int readingMinutes,
        boolean featured,
        List<String> tags,
        int viewCount,
        String contentMd,
        String contentHtml
) {
}
