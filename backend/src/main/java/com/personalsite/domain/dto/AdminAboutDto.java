package com.personalsite.domain.dto;

import java.util.List;

public record AdminAboutDto(
        String bio,
        String resumeUrl,
        Long avatarMediaId,
        String avatarUrl,
        List<TimelineItemDto> timeline,
        List<SkillGroupItemDto> skills
) {
    public record TimelineItemDto(
            Long id,
            String title,
            String kind,
            String startLabel,
            String endLabel,
            int sortOrder
    ) {
    }

    public record SkillGroupItemDto(
            Long id,
            String category,
            int sortOrder,
            List<SkillItemDto> items
    ) {
    }

    public record SkillItemDto(Long id, String name, int sortOrder) {
    }
}
