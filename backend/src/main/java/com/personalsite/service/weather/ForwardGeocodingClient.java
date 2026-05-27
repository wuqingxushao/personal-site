package com.personalsite.service.weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.personalsite.domain.dto.weather.WeatherPlaceDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;

/** Open-Meteo 无结果时，用 Nominatim 正向地理编码（尤其中文地名）。 */
@Component
public class ForwardGeocodingClient {

    private final RestClient restClient;
    private final String nominatimBaseUrl;
    private final String nominatimUserAgent;

    public ForwardGeocodingClient(
            RestClient.Builder restClientBuilder,
            @Value("${weather.reverse-geocode.nominatim-url:https://nominatim.openstreetmap.org}") String nominatimBaseUrl,
            @Value("${weather.reverse-geocode.nominatim-user-agent:personal-site-api/0.1.0}") String nominatimUserAgent
    ) {
        this.restClient = restClientBuilder.build();
        this.nominatimBaseUrl = nominatimBaseUrl;
        this.nominatimUserAgent = nominatimUserAgent;
    }

    public List<WeatherPlaceDto> search(String query) {
        String uri = UriComponentsBuilder.fromHttpUrl(nominatimBaseUrl + "/search")
                .queryParam("q", query.trim())
                .queryParam("format", "json")
                .queryParam("limit", 6)
                .queryParam("accept-language", "zh-CN,zh,en")
                .toUriString();

        try {
            JsonNode root = restClient.get()
                    .uri(uri)
                    .header("User-Agent", nominatimUserAgent)
                    .retrieve()
                    .body(JsonNode.class);
            if (root == null || !root.isArray()) {
                return List.of();
            }
            List<WeatherPlaceDto> out = new ArrayList<>();
            for (JsonNode row : root) {
                String latText = row.path("lat").asText(null);
                String lonText = row.path("lon").asText(null);
                if (latText == null || lonText == null) {
                    continue;
                }
                double lat = Double.parseDouble(latText);
                double lon = Double.parseDouble(lonText);
                String label = formatSearchRow(row);
                if (label.isBlank()) {
                    label = row.path("display_name").asText("");
                }
                label = PlaceLabelFormatter.toSimplified(label.trim());
                if (label.isBlank()) {
                    continue;
                }
                out.add(new WeatherPlaceDto(lat, lon, label));
            }
            return out;
        } catch (RestClientException | NumberFormatException ex) {
            return List.of();
        }
    }

    private static String formatSearchRow(JsonNode row) {
        List<String> parts = new ArrayList<>();
        addPart(parts, row.path("name").asText(null));
        JsonNode address = row.path("address");
        if (!address.isMissingNode()) {
            addPart(parts, address.path("city").asText(null));
            addPart(parts, address.path("town").asText(null));
            addPart(parts, address.path("state").asText(null));
            addPart(parts, address.path("province").asText(null));
        }
        String joined = PlaceLabelFormatter.join(parts);
        if (!joined.isBlank()) {
            return joined;
        }
        String display = row.path("display_name").asText(null);
        if (display == null || display.isBlank()) {
            return "";
        }
        String first = display.split(",")[0].trim();
        return PlaceLabelFormatter.toSimplified(first);
    }

    private static void addPart(List<String> parts, String value) {
        if (value != null && !value.isBlank()) {
            parts.add(value.trim());
        }
    }
}
