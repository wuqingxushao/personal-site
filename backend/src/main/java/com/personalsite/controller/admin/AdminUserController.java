package com.personalsite.controller.admin;

import com.personalsite.common.ApiResponse;
import com.personalsite.domain.dto.AdminUserCreateRequest;
import com.personalsite.domain.dto.AdminUserUpdateRequest;
import com.personalsite.service.AdminUserService;
import com.personalsite.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public ApiResponse<?> list() {
        return ApiResponse.ok(adminUserService.listUsers(SecurityUtils.currentUsername()));
    }

    @PostMapping
    public ApiResponse<?> create(@Valid @RequestBody AdminUserCreateRequest request) {
        return ApiResponse.ok(adminUserService.createUser(request));
    }

    @PatchMapping("/{id}")
    public ApiResponse<?> update(@PathVariable Long id, @RequestBody AdminUserUpdateRequest request) {
        return ApiResponse.ok(adminUserService.updateUser(id, request, SecurityUtils.currentUsername()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> delete(@PathVariable Long id) {
        adminUserService.deleteUser(id, SecurityUtils.currentUsername());
        return ApiResponse.ok(Map.of("deleted", true));
    }
}
