package com.personalsite.controller;

import com.personalsite.common.ApiResponse;
import com.personalsite.domain.dto.ChangePasswordRequest;
import com.personalsite.domain.dto.LoginRequest;
import com.personalsite.domain.dto.RegisterRequest;
import com.personalsite.service.AuthService;
import com.personalsite.util.ClientIpResolver;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<?> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        return ApiResponse.ok(authService.login(request, ClientIpResolver.resolve(httpRequest)));
    }

    @PostMapping("/register")
    public ApiResponse<?> register(@Valid @RequestBody RegisterRequest request, HttpServletRequest httpRequest) {
        return ApiResponse.ok(authService.register(request, ClientIpResolver.resolve(httpRequest)));
    }

    @GetMapping("/me")
    public ApiResponse<?> me(Authentication authentication) {
        return ApiResponse.ok(authService.me(authentication.getName()));
    }

    @PostMapping("/change-password")
    public ApiResponse<?> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        authService.changePassword(authentication.getName(), request);
        return ApiResponse.ok(null);
    }
}
