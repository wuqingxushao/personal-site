package com.personalsite.service.weather;

import com.personalsite.common.BusinessException;
import com.personalsite.config.AppProperties;
import com.personalsite.domain.dto.weather.LocationWeatherDto;
import com.personalsite.service.WeatherPreferencesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WeatherServiceDefaultLocationTest {

    @Mock
    OpenMeteoClient openMeteoClient;

    @Mock
    ForwardGeocodingClient forwardGeocodingClient;

    @Mock
    ReverseGeocodingClient reverseGeocodingClient;

    @Mock
    IpLocationClient ipLocationClient;

    @Mock
    WeatherPreferencesService weatherPreferencesService;

    AppProperties.Weather.DefaultLocation defaultLocation;
    WeatherService weatherService;

    @BeforeEach
    void setUp() {
        defaultLocation = new AppProperties.Weather.DefaultLocation();
        defaultLocation.setEnabled(true);
        defaultLocation.setLat(35.40745);
        defaultLocation.setLon(116.435644);
        weatherService = new WeatherService(
                openMeteoClient,
                forwardGeocodingClient,
                reverseGeocodingClient,
                ipLocationClient,
                weatherPreferencesService
        );
    }

    @Test
    void resolveCurrentUsesDefaultWhenIpUnavailable() {
        when(weatherPreferencesService.getFallbackLocation()).thenReturn(defaultLocation);
        when(ipLocationClient.resolve("127.0.0.1"))
                .thenThrow(new BusinessException(
                        "LOCATION_UNAVAILABLE",
                        "无法根据 IP 推断位置",
                        HttpStatus.BAD_REQUEST
                ));
        when(openMeteoClient.fetchCurrent(35.40745, 116.435644))
                .thenReturn(new OpenMeteoClient.ForecastCurrent(2, 24.0));
        when(reverseGeocodingClient.reverseLabel(35.40745, 116.435644))
                .thenReturn("嘉祥县 · 济宁市 · 山东");

        LocationWeatherDto dto = weatherService.resolveCurrent("127.0.0.1");

        assertThat(dto.lat()).isEqualTo(35.40745);
        assertThat(dto.lon()).isEqualTo(116.435644);
        assertThat(dto.weatherType()).isEqualTo("clear");
        verify(openMeteoClient).fetchCurrent(eq(35.40745), eq(116.435644));
    }

    @Test
    void resolveCurrentThrowsWhenNoDefaultConfigured() {
        defaultLocation.setEnabled(false);
        when(weatherPreferencesService.getFallbackLocation()).thenReturn(defaultLocation);
        when(ipLocationClient.resolve("127.0.0.1"))
                .thenThrow(new BusinessException(
                        "LOCATION_UNAVAILABLE",
                        "无法根据 IP 推断位置",
                        HttpStatus.BAD_REQUEST
                ));

        assertThatThrownBy(() -> weatherService.resolveCurrent("127.0.0.1"))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo("LOCATION_UNAVAILABLE");
    }
}
