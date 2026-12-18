package com.voting.service;

import com.voting.entity.VoterAccount;
import com.voting.repository.VoterAccountRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    private final VoterAccountRepository repository;
    private final PasswordEncoder passwordEncoder;

    public LoginService(
            VoterAccountRepository repository,
            PasswordEncoder passwordEncoder) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean login(String voterId, String password) {

        if (voterId == null || password == null) {
            return false;
        }

        voterId = voterId.trim().toUpperCase();

        VoterAccount account =
                repository.findByVoterId(voterId);

        if (account == null) {
            return false;
        }

        return passwordEncoder.matches(
                password,
                account.getPasswordHash()
        );
    }
}