

package com.example.inspectionmanagement.config;

import com.example.inspectionmanagement.entity.User;
import com.example.inspectionmanagement.enums.Role;
import com.example.inspectionmanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.name:}")
    private String adminName;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    public AdminBootstrap(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (userRepository.existsByRole(Role.SYSTEM_ADMIN)) {
            return;
        }

        if (adminEmail.isBlank() || adminPassword.isBlank()
                || adminName.isBlank()) {
            throw new IllegalStateException(
                    "Initial admin environment variables are required");
        }

        if (adminPassword.length() < 12) {
            throw new IllegalStateException(
                    "Initial admin password must be at least 12 characters");
        }

        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = new User();
            admin.setFullName(adminName);
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.SYSTEM_ADMIN);
            admin.setActive(true);

            userRepository.save(admin);
        }
    }
}
