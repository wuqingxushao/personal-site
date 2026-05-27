package com.personalsite.domain.dto;

import java.util.List;
import java.util.Map;

public record WeatherPreferencesDto(
        String mode,
        String customWeather,
        Double locationLat,
        Double locationLon,
        String locationLabel,
        Map<String, String> backgroundIds,
        Map<String, CustomBackgroundDto> customBackgrounds,
        Map<String, Map<String, CustomBackgroundDto>> presetBackgrounds,
        boolean fallbackEnabled,
        Double fallbackLat,
        Double fallbackLon,
        String fallbackLabel
) {
    public record CustomBackgroundDto(Long mediaId, String url) {
    }
}
