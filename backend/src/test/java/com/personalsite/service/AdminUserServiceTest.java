package com.personalsite.service;

import com.personalsite.common.BusinessException;
import com.personalsite.config.AppProperties;
import com.personalsite.domain.entity.UserEntity;
import com.personalsite.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock
    UserMapper userMapper;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    AppProperties appProperties;

    @InjectMocks
    AdminUserService adminUserService;

    @Test
    void deleteUser_rejectsSelf() {
        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setUsername("alice");

        when(userMapper.selectById(1L)).thenReturn(user);

        assertThatThrownBy(() -> adminUserService.deleteUser(1L, "alice"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("不能删除当前登录账号");
    }
}
