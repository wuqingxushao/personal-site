package com.personalsite.controller.admin;

import com.personalsite.common.ApiResponse;
import com.personalsite.domain.dto.WeatherPreferencesDto;
import com.personalsite.domain.dto.weather.LocationWeatherDto;
import com.personalsite.service.WeatherPreferencesService;
import com.personalsite.service.weather.WeatherService;
import com.personalsite.util.ClientIpResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/weather")
public class AdminWeatherController {

    private final WeatherService weatherService;
    private final WeatherPreferencesService weatherPreferencesService;

    public AdminWeatherController(
            WeatherService weatherService,
            WeatherPreferencesService weatherPreferencesService
    ) {
        this.weatherService = weatherService;
        this.weatherPreferencesService = weatherPreferencesService;
    }

    @GetMapping("/preferences")
    public ApiResponse<WeatherPreferencesDto> preferences() {
        return ApiResponse.ok(weatherPreferencesService.getPreferences());
    }

    @PutMapping("/preferences")
    public ApiResponse<WeatherPreferencesDto> updatePreferences(@RequestBody java.util.Map<String, Object> payload) {
        return ApiResponse.ok(weatherPreferencesService.update(payload));
    }

    @PutMapping("/preferences/custom-background/{weatherType}")
    public ApiResponse<WeatherPreferencesDto> setCustomBackground(
            @PathVariable String weatherType,
            @RequestBody java.util.Map<String, Object> payload
    ) {
        Object mediaId = payload.get("mediaId");
        Long id = mediaId == null || "".equals(String.valueOf(mediaId)) ? null : Long.parseLong(String.valueOf(mediaId));
        return ApiResponse.ok(weatherPreferencesService.setCustomBackground(weatherType, id));
    }

    @DeleteMapping("/preferences/custom-background/{weatherType}")
    public ApiResponse<WeatherPreferencesDto> clearCustomBackground(@PathVariable String weatherType) {
        return ApiResponse.ok(weatherPreferencesService.clearCustomBackground(weatherType));
    }

    @PutMapping("/preferences/preset-background/{weatherType}/{presetId}")
    public ApiResponse<WeatherPreferencesDto> setPresetBackground(
            @PathVariable String weatherType,
            @PathVariable String presetId,
            @RequestBody java.util.Map<String, Object> payload
    ) {
        Object mediaId = payload.get("mediaId");
        Long id = mediaId == null || "".equals(String.valueOf(mediaId))
                ? null
                : Long.parseLong(String.valueOf(mediaId));
        return ApiResponse.ok(weatherPreferencesService.setPresetBackground(weatherType, presetId, id));
    }

    @DeleteMapping("/preferences/preset-background/{weatherType}/{presetId}")
    public ApiResponse<WeatherPreferencesDto> clearPresetBackground(
            @PathVariable String weatherType,
            @PathVariable String presetId
    ) {
        return ApiResponse.ok(weatherPreferencesService.clearPresetBackground(weatherType, presetId));
    }

    /**
     * 根据请求 IP 近似定位并返回实时天气（本地/内网 IP 会失败，可传 lat/lon）。
     */
    @GetMapping("/current")
    public ApiResponse<LocationWeatherDto> current(
            HttpServletRequest request,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lon
    ) {
        if (lat != null && lon != null) {
            return ApiResponse.ok(weatherService.resolveAt(lat, lon));
        }
        String ip = ClientIpResolver.resolve(request);
        return ApiResponse.ok(weatherService.resolveCurrent(ip));
    }
}
