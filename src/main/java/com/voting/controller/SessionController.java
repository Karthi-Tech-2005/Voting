package com.voting.controller;

import com.voting.dto.SessionResponse;
import com.voting.entity.User;
import com.voting.entity.VoterAccount;
import com.voting.entity.VoterMaster;
import com.voting.repository.UserRepository;
import com.voting.repository.VoteRepository;
import com.voting.repository.VoterAccountRepository;
import com.voting.repository.VoterMasterRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class SessionController {
    private final VoterMasterRepository voterMasterRepository;
    private final VoterAccountRepository voterAccountRepository;
    private final UserRepository userRepository;
    private final VoteRepository voteRepository;

    public SessionController(VoterMasterRepository voterMasterRepository,
            VoterAccountRepository voterAccountRepository, UserRepository userRepository,
            VoteRepository voteRepository) {
        this.voterMasterRepository = voterMasterRepository;
        this.voterAccountRepository = voterAccountRepository;
        this.userRepository = userRepository;
        this.voteRepository = voteRepository;
    }

    @GetMapping("/session")
    public ResponseEntity<SessionResponse> session() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String role = authentication.getAuthorities().stream()
                .findFirst().map(Object::toString).orElse("");
        String principal = authentication.getName();

        if ("ROLE_ADMIN".equals(role)) {
            return ResponseEntity.ok(new SessionResponse(role, principal, null, null, null, false, false));
        }

        String voterId = principal == null ? "" : principal.trim().toUpperCase();
        VoterMaster master = voterMasterRepository.findById(voterId).orElse(null);
        User legacyUser = userRepository.findByVoterId(voterId);
        VoterAccount account = voterAccountRepository.findByVoterId(voterId);
        String fullName = master != null && master.getFullName() != null
                ? master.getFullName() : legacyUser != null ? legacyUser.getFullName() : "Voter";
        String approval = account == null || account.getApprovalStatus() == null
                ? "UNKNOWN" : account.getApprovalStatus();
        boolean eligible = master != null && master.isEligible() && master.getAge() >= 18;
        boolean hasVoted = voteRepository.existsByVoterId(voterId);

        return ResponseEntity.ok(new SessionResponse(role, null, voterId, fullName, approval, eligible, hasVoted));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok("Logged out");
    }
}
