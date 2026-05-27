package com.personalsite.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.personalsite.common.BusinessException;
import com.personalsite.config.AppProperties;
import com.personalsite.domain.dto.*;
import com.personalsite.domain.entity.UserEntity;
import com.personalsite.mapper.UserMapper;
import com.personalsite.security.AuthRateLimiter;
import com.personalsite.security.JwtService;
import com.personalsite.security.PasswordPolicy;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final String ROLE_ADMIN = "ADMIN";

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;
    private final AuthRateLimiter rateLimiter;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            AppProperties appProperties,
            AuthRateLimiter rateLimiter
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.appProperties = appProperties;
        this.rateLimiter = rateLimiter;
    }

    public LoginResponse login(LoginRequest request, String clientIp) {
        String rateKey = "login:" + clientIp;
        rateLimiter.checkAllowed(rateKey);
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );
        } catch (AuthenticationException ex) {
            rateLimiter.recordFailure(rateKey);
            throw new BusinessException("INVALID_CREDENTIALS", "用户名或密码错误", HttpStatus.UNAUTHORIZED);
        }
        rateLimiter.clear(rateKey);
        UserEntity user = requireUser(request.username());
        return buildLoginResponse(user);
    }

    @Transactional
    public LoginResponse register(RegisterRequest request, String clientIp) {
        if (!appProperties.getAuth().isRegistrationEnabled()) {
            throw new BusinessException("REGISTRATION_DISABLED", "注册功能已关闭", HttpStatus.FORBIDDEN);
        }
        String rateKey = "register:" + clientIp;
        rateLimiter.checkAllowed(rateKey);

        PasswordPolicy.validate(request.password(), appProperties.getAuth().getPasswordMinLength());
        if (userMapper.selectCount(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getUsername, request.username())) > 0) {
            rateLimiter.recordFailure(rateKey);
            throw new BusinessException("USERNAME_TAKEN", "用户名已被占用", HttpStatus.CONFLICT);
        }

        UserEntity user = new UserEntity();
        user.setUsername(request.username().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(ROLE_ADMIN);
        userMapper.insert(user);
        rateLimiter.clear(rateKey);
        return buildLoginResponse(user);
    }

    public UserProfileDto me(String username) {
        UserEntity user = requireUser(username);
        return toProfile(user);
    }

    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        UserEntity user = requireUser(username);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BusinessException("INVALID_CREDENTIALS", "当前密码不正确", HttpStatus.UNAUTHORIZED);
        }
        PasswordPolicy.validate(request.newPassword(), appProperties.getAuth().getPasswordMinLength());
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userMapper.updateById(user);
    }

    private LoginResponse buildLoginResponse(UserEntity user) {
        String token = jwtService.generateToken(user.getUsername(), user.getRole());
        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getExpirationMinutes(),
                user.getUsername(),
                user.getRole()
        );
    }

    private UserEntity requireUser(String username) {
        UserEntity user = userMapper.selectOne(
                new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, username)
        );
        if (user == null) {
            throw new BusinessException("USER_NOT_FOUND", "用户不存在", HttpStatus.NOT_FOUND);
        }
        return user;
    }

    private UserProfileDto toProfile(UserEntity user) {
        return new UserProfileDto(user.getId(), user.getUsername(), user.getRole(), user.getCreatedAt());
    }
}
