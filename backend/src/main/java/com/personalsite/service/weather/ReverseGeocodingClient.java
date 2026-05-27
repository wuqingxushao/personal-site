package com.personalsite.service.weather;



import com.fasterxml.jackson.databind.JsonNode;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Component;

import org.springframework.web.client.RestClient;

import org.springframework.web.client.RestClientException;

import org.springframework.web.util.UriComponentsBuilder;



import java.util.ArrayList;

import java.util.List;



/**

 * GPS 坐标 → 城市/地名。Open-Meteo 无反向地理编码，故使用 BigDataCloud（主）与 Nominatim（备）。

 */

@Component

public class ReverseGeocodingClient {



    private final RestClient restClient;

    private final String bigDataCloudUrl;

    private final String nominatimBaseUrl;

    private final String nominatimUserAgent;



    public ReverseGeocodingClient(

            RestClient.Builder restClientBuilder,

            @Value("${weather.reverse-geocode.bigdatacloud-url:https://api.bigdatacloud.net/data/reverse-geocode-client}") String bigDataCloudUrl,

            @Value("${weather.reverse-geocode.nominatim-url:https://nominatim.openstreetmap.org}") String nominatimBaseUrl,

            @Value("${weather.reverse-geocode.nominatim-user-agent:personal-site-api/0.1.0}") String nominatimUserAgent

    ) {

        this.restClient = restClientBuilder.build();

        this.bigDataCloudUrl = bigDataCloudUrl;

        this.nominatimBaseUrl = nominatimBaseUrl;

        this.nominatimUserAgent = nominatimUserAgent;

    }



    public String reverseLabel(double lat, double lon) {

        String label = tryBigDataCloud(lat, lon);

        if (!label.isBlank()) {

            return label;

        }

        label = tryNominatim(lat, lon);

        if (!label.isBlank()) {

            return label;

        }

        return formatCoords(lat, lon);

    }



    private String tryBigDataCloud(double lat, double lon) {

        String uri = UriComponentsBuilder.fromHttpUrl(bigDataCloudUrl)

                .queryParam("latitude", lat)

                .queryParam("longitude", lon)

                .queryParam("localityLanguage", "zh-Hans")

                .toUriString();

        try {

            JsonNode root = restClient.get().uri(uri).retrieve().body(JsonNode.class);

            return formatBigDataCloud(root);

        } catch (RestClientException ex) {

            return "";

        }

    }



    private String tryNominatim(double lat, double lon) {

        String uri = UriComponentsBuilder.fromHttpUrl(nominatimBaseUrl + "/reverse")

                .queryParam("lat", lat)

                .queryParam("lon", lon)

                .queryParam("format", "json")

                .queryParam("addressdetails", 1)

                .queryParam("accept-language", "zh-Hans")

                .toUriString();

        try {

            JsonNode root = restClient.get()

                    .uri(uri)

                    .header("User-Agent", nominatimUserAgent)

                    .retrieve()

                    .body(JsonNode.class);

            return formatNominatim(root);

        } catch (RestClientException ex) {

            return "";

        }

    }



    static String formatBigDataCloud(JsonNode root) {

        if (root == null || root.isMissingNode()) {

            return "";

        }

        List<String> parts = new ArrayList<>();

        String city = text(root, "city");

        String locality = text(root, "locality");

        if (!locality.isBlank() && !locality.equals(city)) {

            parts.add(locality);

        }

        if (!city.isBlank()) {

            parts.add(city);

        }

        String region = shortenRegion(text(root, "principalSubdivision"));

        if (!region.isBlank()) {

            parts.add(region);

        }

        return PlaceLabelFormatter.join(parts);

    }



    static String formatNominatim(JsonNode root) {

        if (root == null || root.isMissingNode()) {

            return "";

        }

        JsonNode address = root.path("address");

        if (!address.isMissingNode()) {

            List<String> parts = new ArrayList<>();

            String place = firstNonBlank(

                    text(address, "city"),

                    text(address, "town"),

                    text(address, "village"),

                    text(address, "municipality"),

                    text(address, "county")

            );

            if (!place.isBlank()) {

                parts.add(place);

            }

            String region = shortenRegion(firstNonBlank(

                    text(address, "state"),

                    text(address, "region")

            ));

            if (!region.isBlank()) {

                parts.add(region);

            }

            String joined = PlaceLabelFormatter.join(parts);

            if (!joined.isBlank()) {

                return joined;

            }

        }

        String display = text(root, "display_name");

        if (display.isBlank()) {

            return "";

        }

        String[] segments = display.split(",");

        if (segments.length >= 2) {

            return PlaceLabelFormatter.join(List.of(

                    segments[0].trim(),

                    segments[segments.length - 1].trim()

            ));

        }

        return PlaceLabelFormatter.toSimplified(display.trim());

    }



    private static String shortenRegion(String region) {

        if (region == null || region.isBlank()) {

            return "";

        }

        return region

                .replace("特别行政区", "")

                .replace("自治区", "")

                .replace("省", "")

                .replace("市", "")

                .trim();

    }



    private static String firstNonBlank(String... values) {

        for (String value : values) {

            if (value != null && !value.isBlank()) {

                return value.trim();

            }

        }

        return "";

    }



    private static String text(JsonNode node, String field) {

        if (node == null || node.isMissingNode()) {

            return "";

        }

        String value = node.path(field).asText("");

        return value == null ? "" : value.trim();

    }



    private static String formatCoords(double lat, double lon) {

        return String.format("%.2f, %.2f", lat, lon);

    }

}


