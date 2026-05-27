package com.personalsite.controller.admin;

import com.personalsite.domain.dto.weather.LocationWeatherDto;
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

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AdminWeatherController.class)
@AutoConfigureMockMvc(addFilters = false)
class AdminWeatherControllerTest {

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
    void currentByIpReturnsEnvelope() throws Exception {
        when(weatherService.resolveCurrent(anyString()))
                .thenReturn(new LocationWeatherDto(31.23, 121.47, "上海 · CN", "clear", 0, 22.5));

        mockMvc.perform(get("/api/v1/admin/weather/current"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.lat").value(31.23))
                .andExpect(jsonPath("$.data.weatherType").value("clear"))
                .andExpect(jsonPath("$.data.temperatureC").value(22.5));
    }

    @Test
    void currentByCoordsReturnsEnvelope() throws Exception {
        when(weatherService.resolveAt(30.25, 120.17))
                .thenReturn(new LocationWeatherDto(30.25, 120.17, "杭州", "rain", 61, 18.0));

        mockMvc.perform(get("/api/v1/admin/weather/current").param("lat", "30.25").param("lon", "120.17"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.label").value("杭州"))
                .andExpect(jsonPath("$.data.weatherType").value("rain"));
    }
}
