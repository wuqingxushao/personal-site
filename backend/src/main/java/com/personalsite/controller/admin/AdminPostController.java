package com.personalsite.controller.admin;

import com.personalsite.common.ApiResponse;
import com.personalsite.service.AdminContentService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/posts")
public class AdminPostController {

    private final AdminContentService adminContentService;

    public AdminPostController(AdminContentService adminContentService) {
        this.adminContentService = adminContentService;
    }

    @GetMapping
    public ApiResponse<?> list() {
        return ApiResponse.ok(adminContentService.listPosts());
    }

    @GetMapping("/{id}")
    public ApiResponse<?> get(@PathVariable Long id) {
        return ApiResponse.ok(adminContentService.getPostDetail(id));
    }

    @PostMapping
    public ApiResponse<?> create(@RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(adminContentService.createPost(payload));
    }

    @PutMapping("/{id}")
    public ApiResponse<?> update(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(adminContentService.updatePost(id, payload));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> delete(@PathVariable Long id) {
        adminContentService.deletePost(id);
        return ApiResponse.ok(Map.of("deleted", true));
    }
}
