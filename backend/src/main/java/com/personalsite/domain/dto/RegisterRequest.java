package com.personalsite.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "用户名不能为空")
        @Size(min = 3, max = 64, message = "用户名长度为 3-64 个字符")
        @Pattern(regexp = "^[a-zA-Z0-9_.-]+$", message = "用户名仅允许字母、数字、下划线、点、连字符")
        String username,
        @NotBlank(message = "密码不能为空")
        String password
) {
}
