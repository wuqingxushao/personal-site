package com.personalsite.controller.admin;

import com.personalsite.common.ApiResponse;
import com.personalsite.service.SiteSettingsService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/site")
public class AdminSiteController {

    private final SiteSettingsService siteSettingsService;

    public AdminSiteController(SiteSettingsService siteSettingsService) {
        this.siteSettingsService = siteSettingsService;
    }

    @GetMapping
    public ApiResponse<?> get() {
        return ApiResponse.ok(siteSettingsService.getSite());
    }

    @PutMapping
    public ApiResponse<?> update(@RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(siteSettingsService.update(payload));
    }
}
