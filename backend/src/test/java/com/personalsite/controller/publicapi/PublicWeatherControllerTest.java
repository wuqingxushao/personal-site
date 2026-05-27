package com.personalsite.controller.publicapi;

import com.personalsite.domain.dto.weather.LocationWeatherDto;
import com.personalsite.domain.dto.weather.WeatherPlaceDto;
import com.personalsite.security.JwtAuthFilter;
import com.personalsite.service.ApiRequestLogService;
import com.personalsite.service.WeatherPreferencesService;
import com.personalsite.service.weather.WeatherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PublicWeatherController.class)
@AutoConfigureMockMvc(addFilters = false)
class PublicWeatherControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    WeatherService weatherService;

    @MockBean
    WeatherPreferencesService weatherPreferencesService;

    @MockBean
    JwtAuthFilter jwtAuthFilter;

    @MockBean
    ApiRequestLogService apiRequestLogService;

    @Test
    void weatherAtReturnsEnvelope() throws Exception {
        when(weatherService.resolveAt(31.23, 121.47))
                .thenReturn(new LocationWeatherDto(31.23, 121.47, "上海 · CN", "rain", 61, 18.0));

        mockMvc.perform(get("/api/v1/public/weather").param("lat", "31.23").param("lon", "121.47"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.label").value("上海 · CN"))
                .andExpect(jsonPath("$.data.weatherType").value("rain"));
    }

    @Test
    void placesSearchReturnsList() throws Exception {
        when(weatherService.searchPlaces(eq("杭州")))
                .thenReturn(List.of(new WeatherPlaceDto(30.25, 120.17, "杭州 · Zhejiang · CN")));

        mockMvc.perform(get("/api/v1/public/weather/places").param("q", "杭州"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].label").value("杭州 · Zhejiang · CN"));
    }
}
