package com.personalsite.domain.dto;

public record SiteNavModuleDto(
        String id,
        String label,
        String path,
        String routeName,
        boolean enabled,
        int order
) {
}
