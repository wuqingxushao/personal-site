package com.personalsite.domain.dto;

public record SiteThemeDto(
        SiteThemeScopeDto admin,
        SiteThemeScopeDto publicTheme
) {
    public record SiteThemeScopeDto(String textColor, String mutedColor, String fontSizeBase) {
    }
}
