package com.personalsite.controller.admin;

import com.personalsite.common.ApiResponse;
import com.personalsite.service.ApiRequestLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/api-logs")
public class AdminApiLogController {

    private final ApiRequestLogService apiRequestLogService;

    public AdminApiLogController(ApiRequestLogService apiRequestLogService) {
        this.apiRequestLogService = apiRequestLogService;
    }

    @GetMapping
    public ApiResponse<?> list(
            @RequestParam(required = false) Long page,
            @RequestParam(required = false) Long size
    ) {
        var result = apiRequestLogService.list(page, size);
        return ApiResponse.ok(result.items(), result.meta());
    }

    @GetMapping("/{id}")
    public ApiResponse<?> get(@PathVariable Long id) {
        return ApiResponse.ok(apiRequestLogService.get(id));
    }
}
