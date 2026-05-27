package com.personalsite.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdminUserCreateRequest(
        @NotBlank @Size(min = 2, max = 64) String username,
        @NotBlank String password,
        String role
) {
}
