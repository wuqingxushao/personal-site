package com.personalsite.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.personalsite.common.BusinessException;
import com.personalsite.config.AppProperties;
import com.personalsite.domain.dto.AdminUserCreateRequest;
import com.personalsite.domain.dto.AdminUserDto;
import com.personalsite.domain.dto.AdminUserUpdateRequest;
import com.personalsite.domain.entity.UserEntity;
import com.personalsite.mapper.UserMapper;
import com.personalsite.security.PasswordPolicy;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class AdminUserService {

    private static final String ROLE_ADMIN = "ADMIN";

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;

    public AdminUserService(
            UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            AppProperties appProperties
    ) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.appProperties = appProperties;
    }

    public List<AdminUserDto> listUsers(String currentUsername) {
        List<UserEntity> users = userMapper.selectList(
                new LambdaQueryWrapper<UserEntity>().orderByAsc(UserEntity::getId)
        );
        return users.stream()
                .sorted(Comparator.comparing(UserEntity::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(user -> toDto(user, Objects.equals(user.getUsername(), currentUsername)))
                .toList();
    }

    @Transactional
    public AdminUserDto createUser(AdminUserCreateRequest request) {
        String username = request.username().trim();
        PasswordPolicy.validate(request.password(), appProperties.getAuth().getPasswordMinLength());

        if (userMapper.selectCount(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, username)) > 0) {
            throw new BusinessException("USERNAME_TAKEN", "用户名已被占用", HttpStatus.CONFLICT);
        }

        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(normalizeRole(request.role()));
        userMapper.insert(user);
        return toDto(user, false);
    }

    @Transactional
    public AdminUserDto updateUser(Long id, AdminUserUpdateRequest request, String currentUsername) {
        UserEntity user = requireUserById(id);
        boolean changed = false;

        if (request.role() != null && !request.role().isBlank()) {
            String role = normalizeRole(request.role());
            if (!role.equals(user.getRole())) {
                user.setRole(role);
                changed = true;
            }
        }

        if (request.password() != null && !request.password().isBlank()) {
            PasswordPolicy.validate(request.password(), appProperties.getAuth().getPasswordMinLength());
            user.setPasswordHash(passwordEncoder.encode(request.password()));
            changed = true;
        }

        if (changed) {
            userMapper.updateById(user);
        }

        return toDto(user, Objects.equals(user.getUsername(), currentUsername));
    }

    @Transactional
    public void deleteUser(Long id, String currentUsername) {
        UserEntity user = requireUserById(id);
        if (Objects.equals(user.getUsername(), currentUsername)) {
            throw new BusinessException("CANNOT_DELETE_SELF", "不能删除当前登录账号", HttpStatus.BAD_REQUEST);
        }

        Long total = userMapper.selectCount(new LambdaQueryWrapper<>());
        if (total != null && total <= 1) {
            throw new BusinessException("LAST_ADMIN", "至少保留一个管理员账号", HttpStatus.BAD_REQUEST);
        }

        userMapper.deleteById(id);
    }

    private UserEntity requireUserById(Long id) {
        UserEntity user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("USER_NOT_FOUND", "用户不存在", HttpStatus.NOT_FOUND);
        }
        return user;
    }

    private static String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return ROLE_ADMIN;
        }
        String normalized = role.trim().toUpperCase();
        if (!ROLE_ADMIN.equals(normalized)) {
            throw new BusinessException("INVALID_ROLE", "仅支持 ADMIN 角色", HttpStatus.BAD_REQUEST);
        }
        return normalized;
    }

    private static AdminUserDto toDto(UserEntity user, boolean currentUser) {
        return new AdminUserDto(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getCreatedAt(),
                currentUser
        );
    }
}
