package com.personalsite.controller.admin;

import com.personalsite.common.ApiResponse;
import com.personalsite.service.AdminContentService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/projects")
public class AdminProjectController {

    private final AdminContentService adminContentService;

    public AdminProjectController(AdminContentService adminContentService) {
        this.adminContentService = adminContentService;
    }

    @GetMapping
    public ApiResponse<?> list() {
        return ApiResponse.ok(adminContentService.listProjects());
    }

    @GetMapping("/{id}")
    public ApiResponse<?> get(@PathVariable Long id) {
        return ApiResponse.ok(adminContentService.getProjectDetail(id));
    }

    @PostMapping
    public ApiResponse<?> create(@RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(adminContentService.createProject(payload));
    }

    @PutMapping("/{id}")
    public ApiResponse<?> update(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(adminContentService.updateProject(id, payload));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> delete(@PathVariable Long id) {
        adminContentService.deleteProject(id);
        return ApiResponse.ok(Map.of("deleted", true));
    }
}
