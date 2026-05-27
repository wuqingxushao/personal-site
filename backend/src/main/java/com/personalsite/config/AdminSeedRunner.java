package com.personalsite.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.personalsite.domain.entity.UserEntity;
import com.personalsite.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminSeedRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeedRunner.class);

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;

    public AdminSeedRunner(UserMapper userMapper, PasswordEncoder passwordEncoder, AppProperties appProperties) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.appProperties = appProperties;
    }

    @Override
    public void run(ApplicationArguments args) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<>());
        if (count != null && count > 0) {
            return;
        }
        UserEntity admin = new UserEntity();
        admin.setUsername(appProperties.getAdmin().getUsername());
        admin.setPasswordHash(passwordEncoder.encode(appProperties.getAdmin().getPassword()));
        admin.setRole("ADMIN");
        userMapper.insert(admin);
        log.info("Seeded default admin user '{}'", admin.getUsername());
    }
}
