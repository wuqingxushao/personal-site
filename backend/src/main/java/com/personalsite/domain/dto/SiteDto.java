package com.personalsite.domain.dto;

import java.util.List;

public record SiteDto(
        String name,
        String tagline,
        String email,
        boolean available,
        List<SocialLinkDto> social,
        List<SiteNavModuleDto> navModules,
        SiteThemeDto theme,
        SiteHomeDto home
) {
    public record SocialLinkDto(String label, String href) {
    }
}
