package com.personalsite.service.weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.personalsite.common.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class IpLocationClient {

    private final RestClient restClient;

    public IpLocationClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    public IpCoords resolve(String clientIp) {
        if (clientIp == null || clientIp.isBlank() || isPrivateOrLocal(clientIp)) {
            throw new BusinessException(
                    "LOCATION_UNAVAILABLE",
                    "无法根据 IP 推断位置，请使用浏览器定位或搜索城市",
                    HttpStatus.BAD_REQUEST
            );
        }

        String uri = UriComponentsBuilder
                .fromHttpUrl("http://ip-api.com/json/{ip}")
                .queryParam("fields", "status,message,lat,lon,city,regionName,country")
                .queryParam("lang", "zh-CN")
                .buildAndExpand(clientIp)
                .toUriString();

        try {
            JsonNode root = restClient.get().uri(uri).retrieve().body(JsonNode.class);
            if (root == null || !"success".equalsIgnoreCase(root.path("status").asText())) {
                throw ipLookupFailed();
            }
            if (!root.path("lat").isNumber() || !root.path("lon").isNumber()) {
                throw ipLookupFailed();
            }
            String label = formatLabel(
                    root.path("city").asText(null),
                    root.path("regionName").asText(null),
                    root.path("country").asText(null)
            );
            return new IpCoords(root.path("lat").asDouble(), root.path("lon").asDouble(), label);
        } catch (RestClientException ex) {
            throw ipLookupFailed();
        }
    }

    private static boolean isPrivateOrLocal(String ip) {
        if ("127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            return true;
        }
        if (ip.startsWith("10.") || ip.startsWith("192.168.") || ip.startsWith("172.")) {
            return true;
        }
        return ip.startsWith("fe80:") || ip.startsWith("fc") || ip.startsWith("fd");
    }

    private static String formatLabel(String city, String region, String country) {
        StringBuilder sb = new StringBuilder();
        if (city != null && !city.isBlank()) {
            sb.append(city.trim());
        }
        if (region != null && !region.isBlank()) {
            if (!sb.isEmpty()) {
                sb.append(" · ");
            }
            sb.append(region.trim());
        }
        if (country != null && !country.isBlank()) {
            if (!sb.isEmpty()) {
                sb.append(" · ");
            }
            sb.append(country.trim());
        }
        return sb.toString();
    }

    private static BusinessException ipLookupFailed() {
        return new BusinessException(
                "LOCATION_UNAVAILABLE",
                "无法根据 IP 推断位置，请使用浏览器定位或搜索城市",
                HttpStatus.BAD_GATEWAY
        );
    }

    public record IpCoords(double lat, double lon, String label) {
    }
}
