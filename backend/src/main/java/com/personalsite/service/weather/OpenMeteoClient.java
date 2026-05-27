package com.personalsite.service.weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.personalsite.common.BusinessException;
import com.personalsite.domain.dto.weather.WeatherPlaceDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;

@Component
public class OpenMeteoClient {

    private final RestClient restClient;
    private final String forecastBaseUrl;
    private final String geocodingBaseUrl;

    public OpenMeteoClient(
            RestClient.Builder restClientBuilder,
            @Value("${weather.open-meteo.forecast-url:https://api.open-meteo.com/v1/forecast}") String forecastBaseUrl,
            @Value("${weather.open-meteo.geocoding-url:https://geocoding-api.open-meteo.com/v1}") String geocodingBaseUrl
    ) {
        this.restClient = restClientBuilder.build();
        this.forecastBaseUrl = forecastBaseUrl;
        this.geocodingBaseUrl = geocodingBaseUrl;
    }

    public ForecastCurrent fetchCurrent(double lat, double lon) {
        String uri = UriComponentsBuilder.fromHttpUrl(forecastBaseUrl)
                .queryParam("latitude", lat)
                .queryParam("longitude", lon)
                .queryParam("current", "weather_code,temperature_2m")
                .queryParam("timezone", "auto")
                .toUriString();

        try {
            JsonNode root = restClient.get().uri(uri).retrieve().body(JsonNode.class);
            JsonNode current = root != null ? root.path("current") : null;
            if (current == null || current.isMissingNode()) {
                throw upstreamFailed();
            }
            int code = current.path("weather_code").asInt(-1);
            if (code < 0) {
                throw upstreamFailed();
            }
            JsonNode tempNode = current.path("temperature_2m");
            Double temperature = tempNode.isNumber() ? tempNode.doubleValue() : null;
            return new ForecastCurrent(code, temperature);
        } catch (RestClientException ex) {
            throw upstreamFailed();
        }
    }

    public List<WeatherPlaceDto> searchPlaces(String query) {
        String trimmed = query.trim();
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(geocodingBaseUrl + "/search")
                .queryParam("name", trimmed)
                .queryParam("count", 8)
                .queryParam("language", "zh")
                .queryParam("format", "json");
        if (containsCjk(trimmed)) {
            builder.queryParam("countryCode", "CN");
        }
        String uri = builder.toUriString();

        try {
            JsonNode root = restClient.get().uri(uri).retrieve().body(JsonNode.class);
            JsonNode results = root != null ? root.path("results") : null;
            if (results == null || !results.isArray()) {
                return List.of();
            }
            List<WeatherPlaceDto> out = new ArrayList<>();
            for (JsonNode row : results) {
                if (!row.path("latitude").isNumber() || !row.path("longitude").isNumber()) {
                    continue;
                }
                double lat = row.path("latitude").asDouble();
                double lon = row.path("longitude").asDouble();
                String label = formatPlaceRow(row);
                if (label.isBlank()) {
                    label = formatCoords(lat, lon);
                }
                out.add(new WeatherPlaceDto(lat, lon, label));
            }
            return out;
        } catch (RestClientException ex) {
            throw new BusinessException("WEATHER_UPSTREAM", "地点搜索服务暂不可用", HttpStatus.BAD_GATEWAY);
        }
    }

    private static boolean containsCjk(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Character.UnicodeScript.of(text.charAt(i)) == Character.UnicodeScript.HAN) {
                return true;
            }
        }
        return false;
    }

    private static String formatPlaceRow(JsonNode row) {
        List<String> parts = new ArrayList<>();
        addPart(parts, row.path("name").asText(null));
        addPart(parts, row.path("admin1").asText(null));
        addPart(parts, row.path("admin2").asText(null));
        return PlaceLabelFormatter.join(parts);
    }

    private static void addPart(List<String> parts, String value) {
        if (value != null && !value.isBlank()) {
            parts.add(value.trim());
        }
    }

    private static String formatCoords(double lat, double lon) {
        return String.format("%.2f, %.2f", lat, lon);
    }

    private static BusinessException upstreamFailed() {
        return new BusinessException("WEATHER_UPSTREAM", "天气服务暂不可用", HttpStatus.BAD_GATEWAY);
    }

    public record ForecastCurrent(int weatherCode, Double temperatureC) {
    }
}
