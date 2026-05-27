package com.personalsite.service.weather;

import com.personalsite.common.BusinessException;
import com.personalsite.config.AppProperties;
import com.personalsite.domain.dto.weather.LocationWeatherDto;
import com.personalsite.domain.dto.weather.WeatherPlaceDto;
import com.personalsite.service.WeatherPreferencesService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WeatherService {

    private final OpenMeteoClient openMeteoClient;
    private final ForwardGeocodingClient forwardGeocodingClient;
    private final ReverseGeocodingClient reverseGeocodingClient;
    private final IpLocationClient ipLocationClient;
    private final WeatherPreferencesService weatherPreferencesService;

    public WeatherService(
            OpenMeteoClient openMeteoClient,
            ForwardGeocodingClient forwardGeocodingClient,
            ReverseGeocodingClient reverseGeocodingClient,
            IpLocationClient ipLocationClient,
            WeatherPreferencesService weatherPreferencesService
    ) {
        this.openMeteoClient = openMeteoClient;
        this.forwardGeocodingClient = forwardGeocodingClient;
        this.reverseGeocodingClient = reverseGeocodingClient;
        this.ipLocationClient = ipLocationClient;
        this.weatherPreferencesService = weatherPreferencesService;
    }

    public LocationWeatherDto resolveAt(double lat, double lon) {
        validateCoordinates(lat, lon);
        OpenMeteoClient.ForecastCurrent forecast = openMeteoClient.fetchCurrent(lat, lon);
        String label = reverseGeocodingClient.reverseLabel(lat, lon);
        return toDto(lat, lon, label, forecast);
    }

    public LocationWeatherDto resolveCurrent(String clientIp) {
        try {
            IpLocationClient.IpCoords coords = ipLocationClient.resolve(clientIp);
            String label = coords.label();
            if (label == null || label.isBlank()) {
                label = reverseGeocodingClient.reverseLabel(coords.lat(), coords.lon());
            }
            OpenMeteoClient.ForecastCurrent forecast =
                    openMeteoClient.fetchCurrent(coords.lat(), coords.lon());
            return toDto(coords.lat(), coords.lon(), label, forecast);
        } catch (BusinessException ex) {
            AppProperties.Weather.DefaultLocation defaultLocation = weatherPreferencesService.getFallbackLocation();
            if ("LOCATION_UNAVAILABLE".equals(ex.getCode()) && defaultLocation.isEnabled()) {
                return resolveAt(defaultLocation.getLat(), defaultLocation.getLon());
            }
            throw ex;
        }
    }

    public List<WeatherPlaceDto> searchPlaces(String query) {
        if (query == null || query.trim().length() < 2) {
            return List.of();
        }
        List<WeatherPlaceDto> primary = openMeteoClient.searchPlaces(query);
        if (!primary.isEmpty()) {
            return primary;
        }
        return forwardGeocodingClient.search(query);
    }

    private static LocationWeatherDto toDto(
            double lat,
            double lon,
            String label,
            OpenMeteoClient.ForecastCurrent forecast
    ) {
        String weatherType = WeatherTypeMapper.fromWmoCode(forecast.weatherCode());
        return new LocationWeatherDto(
                lat,
                lon,
                label,
                weatherType,
                forecast.weatherCode(),
                forecast.temperatureC()
        );
    }

    private static void validateCoordinates(double lat, double lon) {
        if (!Double.isFinite(lat) || !Double.isFinite(lon)) {
            throw new BusinessException("INVALID_COORDS", "坐标无效", HttpStatus.BAD_REQUEST);
        }
        if (lat < -90 || lat > 90 || lon < -180 || lon > 180) {
            throw new BusinessException("INVALID_COORDS", "坐标超出有效范围", HttpStatus.BAD_REQUEST);
        }
    }
}
