package com.personalsite.controller.admin;

import com.personalsite.common.ApiResponse;
import com.personalsite.service.AdminContentService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/contact-messages")
public class AdminContactController {

    private final AdminContentService adminContentService;

    public AdminContactController(AdminContentService adminContentService) {
        this.adminContentService = adminContentService;
    }

    @GetMapping
    public ApiResponse<?> list() {
        return ApiResponse.ok(adminContentService.listContactMessages());
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        String status = payload.get("status");
        return ApiResponse.ok(adminContentService.updateContactStatus(id, status));
    }
}
