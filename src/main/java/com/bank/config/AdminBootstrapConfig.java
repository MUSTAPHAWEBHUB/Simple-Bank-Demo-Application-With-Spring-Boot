package com.bank.config;

import com.bank.entity.User;
import com.bank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class AdminBootstrapConfig {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Value("${app.super-admin.username:superadmin}")
    private String superAdminUsername;

    @Value("${app.super-admin.password:Admin@123456}")
    private String superAdminPassword;

    @Bean
    public CommandLineRunner seedSuperAdmin() {
        return args -> {
            User existing = userRepository.findByUsernameIgnoreCase(superAdminUsername);
            if (existing != null) {
                if (existing.getRoles() == null || !existing.getRoles().contains("ROLE_SUPER_ADMIN")) {
                    existing.setRoles(List.of("ROLE_SUPER_ADMIN", "ROLE_USER"));
                    userRepository.save(existing);
                }
                return;
            }

            User superAdmin = User.builder()
                    .firstname("Super")
                    .lastname("Admin")
                    .username(superAdminUsername)
                    .password(passwordEncoder.encode(superAdminPassword))
                    .gender(User.Gender.OTHER)
                    .roles(List.of("ROLE_SUPER_ADMIN", "ROLE_USER"))
                    .build();

            userRepository.save(superAdmin);
        };
    }
}
