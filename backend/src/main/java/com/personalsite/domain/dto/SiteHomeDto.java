package com.personalsite.domain.dto;

public record SiteHomeDto(
        String heroEyebrow,
        String heroQuote,
        String heroMotto,
        SiteHomeCtaDto primaryCta,
        SiteHomeCtaDto secondaryCta,
        SiteHomeSectionDto recentLogs,
        SiteHomeSectionDto featuredWorks,
        String availableLabel
) {
    public record SiteHomeCtaDto(String label, String path) {
    }

    public record SiteHomeSectionDto(String title, String linkLabel, int limit) {
    }
}
