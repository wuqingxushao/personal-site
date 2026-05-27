package com.personalsite.service.weather;

import java.util.Set;

public final class WeatherTypeMapper {

    public static final Set<String> SITE_WEATHER_TYPES = Set.of("rain", "snow", "clear", "fog");

    private WeatherTypeMapper() {
    }

    public static String fromWmoCode(int code) {
        if (code == 0) {
            return "clear";
        }
        if (code >= 1 && code <= 3) {
            return "clear";
        }
        if (code >= 45 && code <= 48) {
            return "fog";
        }
        if (code >= 51 && code <= 67) {
            return "fog";
        }
        if (code >= 71 && code <= 77) {
            return "snow";
        }
        if (code >= 80 && code <= 82) {
            return "rain";
        }
        if (code >= 85 && code <= 86) {
            return "snow";
        }
        if (code >= 95 && code <= 99) {
            return "rain";
        }
        return "fog";
    }
}
