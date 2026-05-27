package com.personalsite.domain.dto.weather;

public record WeatherPlaceDto(
        double lat,
        double lon,
        String label
) {
}
