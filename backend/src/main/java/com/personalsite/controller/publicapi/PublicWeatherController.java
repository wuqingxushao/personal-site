package com.personalsite.controller.publicapi;



import com.personalsite.common.ApiResponse;

import com.personalsite.common.BusinessException;

import com.personalsite.domain.dto.weather.LocationWeatherDto;

import com.personalsite.domain.dto.weather.WeatherPlaceDto;

import com.personalsite.domain.dto.WeatherPreferencesDto;

import com.personalsite.service.WeatherPreferencesService;

import com.personalsite.service.weather.WeatherService;

import com.personalsite.util.ClientIpResolver;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.DeleteMapping;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RequestPart;

import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.multipart.MultipartFile;



import java.util.List;



@RestController

@RequestMapping("/api/v1/public/weather")

public class PublicWeatherController {



    private final WeatherService weatherService;

    private final WeatherPreferencesService weatherPreferencesService;



    public PublicWeatherController(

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



    @PostMapping("/preferences/custom-background/{weatherType}")

    public ApiResponse<WeatherPreferencesDto> uploadCustomBackground(

            @PathVariable String weatherType,

            @RequestPart("file") MultipartFile file,

            Authentication authentication

    ) {

        requireAdmin(authentication);

        return ApiResponse.ok(weatherPreferencesService.uploadCustomBackground(weatherType, file));

    }



    @DeleteMapping("/preferences/custom-background/{weatherType}")

    public ApiResponse<WeatherPreferencesDto> clearCustomBackground(

            @PathVariable String weatherType,

            Authentication authentication

    ) {

        requireAdmin(authentication);

        return ApiResponse.ok(weatherPreferencesService.clearCustomBackground(weatherType));

    }



    /**

     * 根据经纬度获取地名 + 实时天气（站点四档：rain/snow/clear/fog）。

     */

    @GetMapping

    public ApiResponse<LocationWeatherDto> at(

            @RequestParam double lat,

            @RequestParam double lon

    ) {

        return ApiResponse.ok(weatherService.resolveAt(lat, lon));

    }



    /**

     * 根据访问者 IP 近似定位并返回天气（本地开发 IP 可能不可用，需改用经纬度接口）。

     */

    @GetMapping("/current")

    public ApiResponse<LocationWeatherDto> current(HttpServletRequest request) {

        String ip = ClientIpResolver.resolve(request);

        return ApiResponse.ok(weatherService.resolveCurrent(ip));

    }



    @GetMapping("/places")

    public ApiResponse<List<WeatherPlaceDto>> places(@RequestParam("q") String q) {

        return ApiResponse.ok(weatherService.searchPlaces(q));

    }



    private static void requireAdmin(Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {

            throw new BusinessException("UNAUTHORIZED", "请先登录管理员账号", HttpStatus.UNAUTHORIZED);

        }

        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));

        if (!admin) {

            throw new BusinessException("FORBIDDEN", "需要管理员权限", HttpStatus.FORBIDDEN);

        }

    }

}


