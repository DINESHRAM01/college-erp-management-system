package com.college.erp.config;

import com.college.erp.entity.User;
import com.college.erp.enums.Role;
import com.college.erp.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Component
public class AdminInitializer
        implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    public AdminInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (userRepository.existsByRole(Role.ADMIN)) {
            return;
        }

        if (adminEmail.isBlank()
                || adminPassword.isBlank()) {

            throw new IllegalStateException(
                    "Initial admin credentials must be configured"
            );
        }

        String email = adminEmail.trim()
                .toLowerCase(Locale.ROOT);

        if (adminPassword.length() < 12
                || adminPassword.getBytes(
                StandardCharsets.UTF_8).length > 72) {

            throw new IllegalStateException(
                    "Admin password must contain at least "
                            + "12 characters and at most 72 UTF-8 bytes"
            );
        }

        if (userRepository.existsByEmail(email)) {

            throw new IllegalStateException(
                    "Initial admin email is already registered"
            );
        }

        User admin = new User(
                email,
                passwordEncoder.encode(adminPassword),
                Role.ADMIN
        );

        userRepository.save(admin);

        System.out.println(
                "Initial admin account created successfully"
        );
    }
}