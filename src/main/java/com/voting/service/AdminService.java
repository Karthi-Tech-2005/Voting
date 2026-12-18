package com.voting.service;

import com.voting.entity.Admin;
import com.voting.repository.AdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminService {
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean login(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isBlank()) return false;
        Admin admin = adminRepository.findByUsername(username.trim());
        return admin != null && admin.getPasswordHash() != null
                && passwordEncoder.matches(password, admin.getPasswordHash());
    }
}
