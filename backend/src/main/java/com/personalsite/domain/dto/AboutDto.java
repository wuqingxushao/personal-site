package com.personalsite.domain.dto;

import java.util.List;

public record AboutDto(
        String bio,
        String resumeUrl,
        List<TimelineDto> timeline,
        List<SkillGroupDto> skills
) {
    public record TimelineDto(String title, String kind, String start, String end) {
    }

    public record SkillGroupDto(String category, List<String> items) {
    }
}
