package com.voting.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.voting.repository.CandidateRepository;
import com.voting.repository.VoterAccountRepository;
import com.voting.repository.VoterMasterRepository;
import com.voting.repository.VoteRepository;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final VoterAccountRepository voterAccountRepository;
    private final VoterMasterRepository voterMasterRepository;
    private final CandidateRepository candidateRepository;
    private final VoteRepository voteRepository;

    public DashboardController(
            VoterAccountRepository voterAccountRepository,
            VoterMasterRepository voterMasterRepository,
            CandidateRepository candidateRepository,
            VoteRepository voteRepository) {
        this.voterAccountRepository = voterAccountRepository;
        this.voterMasterRepository = voterMasterRepository;
        this.candidateRepository = candidateRepository;
        this.voteRepository = voteRepository;
    }

    // Registered accounts created through the current signup flow.
    @GetMapping("/users")
    public long totalUsers() {
        return voterAccountRepository.count();
    }

    // All eligible voters in voter_master, whether registered or not.
    @GetMapping("/voters")
    public long totalVoters() {
        return voterMasterRepository.countByEligibleTrue();
    }

    @GetMapping("/votes")
    public long totalVotes() {
        return voteRepository.count();
    }

    @GetMapping("/candidates")
    public long totalCandidates() {
        return candidateRepository.count();
    }

    // Eligible voters who have not yet cast a vote.
    @GetMapping("/pending")
    public long pendingVoters() {
        long eligibleVoters = voterMasterRepository.countByEligibleTrue();
        long eligibleVotersWhoVoted = voteRepository.countDistinctEligibleVotersWhoVoted();
        return Math.max(0L, eligibleVoters - eligibleVotersWhoVoted);
    }
}
