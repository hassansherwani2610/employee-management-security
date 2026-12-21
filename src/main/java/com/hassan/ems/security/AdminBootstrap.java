package com.hassan.ems.security;

import com.hassan.ems.config.BootstrapAdminProperties;
import com.hassan.ems.entity.User;
import com.hassan.ems.enums.Role;
import com.hassan.ems.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Locale;

@Slf4j
@Component
public class AdminBootstrap implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final BootstrapAdminProperties properties;

    public AdminBootstrap(UserRepository userRepository, PasswordEncoder passwordEncoder, BootstrapAdminProperties properties) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.existsByRole(Role.ADMIN)) {
            log.warn("No ADMIN role exists in our system.");
            return;
        }
        if (!StringUtils.hasText(properties.getEmail()) || !StringUtils.hasText(properties.getPassword())) {
            log.warn("No ADMIN user exists and ADMIN_EMAIL / ADMIN_PASSWORD are not set. Nobody can manage roles.");
            return;
        }
        userRepository.save(User.builder()
                .email(properties.getEmail().trim().toLowerCase(Locale.ROOT))
                .password(passwordEncoder.encode(properties.getPassword()))
                .role(Role.ADMIN)
                .enabled(true)
                .build());
        log.info("Bootstrap admin created: {}", properties.getEmail());
    }
}