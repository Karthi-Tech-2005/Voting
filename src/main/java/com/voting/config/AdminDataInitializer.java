package com.voting.config;

import com.voting.entity.Admin;
import com.voting.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminDataInitializer {
    @Bean
    CommandLineRunner createAdmin(AdminRepository repository, PasswordEncoder encoder,
            @Value("${app.admin.username:}") String username,
            @Value("${app.admin.password:}") String password) {
        return args -> {
            if (username == null || username.isBlank() || password == null || password.length() < 12) {
                System.out.println("Admin bootstrap skipped. Set APP_ADMIN_USERNAME and APP_ADMIN_PASSWORD (12+ chars) to create an admin.");
                return;
            }
            if (repository.findByUsername(username.trim()) != null) {
                System.out.println("Configured admin already exists; existing password was not changed.");
                return;
            }
            if (repository.count() > 0) {
                System.out.println("Admin bootstrap skipped because an admin account already exists. Use the existing account; no additional admin was created.");
                return;
            }
            Admin admin = new Admin();
            admin.setUsername(username.trim());
            admin.setPasswordHash(encoder.encode(password));
            repository.save(admin);
            System.out.println("Initial admin account created from environment configuration.");
        };
    }
}
