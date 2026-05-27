package com.personalsite.controller.admin;

import com.personalsite.common.ApiResponse;
import com.personalsite.service.AdminContentService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/about")
public class AdminAboutController {

    private final AdminContentService adminContentService;

    public AdminAboutController(AdminContentService adminContentService) {
        this.adminContentService = adminContentService;
    }

    @GetMapping
    public ApiResponse<?> get() {
        return ApiResponse.ok(adminContentService.getAboutDetail());
    }

    @PutMapping
    public ApiResponse<?> update(@RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(adminContentService.updateAboutDetail(payload));
    }
}
