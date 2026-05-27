package com.personalsite.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.personalsite.domain.entity.UserEntity;
import com.personalsite.mapper.UserMapper;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminUserDetailsService implements UserDetailsService {

    private final UserMapper userMapper;

    public AdminUserDetailsService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity entity = userMapper.selectOne(
                new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, username)
        );
        if (entity == null) {
            throw new UsernameNotFoundException("User not found");
        }
        return User.builder()
                .username(entity.getUsername())
                .password(entity.getPasswordHash())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + entity.getRole())))
                .build();
    }
}
