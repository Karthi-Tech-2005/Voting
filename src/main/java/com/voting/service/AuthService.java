package com.voting.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.voting.entity.VoterAccount;
import com.voting.entity.VoterMaster;
import com.voting.repository.VoterAccountRepository;
import com.voting.repository.VoterMasterRepository;

@Service
public class AuthService {

    private final VoterAccountRepository accountRepository;
    private final VoterMasterRepository voterMasterRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(VoterAccountRepository accountRepository,
                       VoterMasterRepository voterMasterRepository,
                       PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.voterMasterRepository = voterMasterRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Returns null only when the account is authenticated, approved and eligible.
     * Status details are disclosed only after the supplied password is verified.
     */
    public String loginError(String voterId, String password) {
        if (voterId == null || password == null) return "Voter ID and password are required";

        String normalizedId = voterId.trim().toUpperCase();
        VoterAccount account = accountRepository.findByVoterId(normalizedId);
        if (account == null) return "Please register before logging in.";

        if (!passwordEncoder.matches(password, account.getPasswordHash()))
            return "Invalid Voter ID or Password";

        String status = account.getApprovalStatus() == null ? "PENDING" : account.getApprovalStatus();
        if ("PENDING".equalsIgnoreCase(status))
            return "Your account is waiting for admin approval.";
        if ("REJECTED".equalsIgnoreCase(status)) {
            String reason = account.getRejectionReason();
            return "Your registration has been rejected. Reason: "
                    + (reason == null || reason.isBlank() ? "No reason provided." : reason);
        }

        VoterMaster voter = voterMasterRepository.findById(normalizedId).orElse(null);
        if (voter == null || !voter.isEligible() || voter.getAge() < 18)
            return "Sorry, you are not eligible to vote.";
        if (!"APPROVED".equalsIgnoreCase(status))
            return "Your account is waiting for admin approval.";
        return null;
    }
}
