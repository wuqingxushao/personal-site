package com.personalsite.domain.dto.weather;

public record LocationWeatherDto(
        double lat,
        double lon,
        String label,
        String weatherType,
        int weatherCode,
        Double temperatureC
) {
}
