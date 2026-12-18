package com.voting.service;

import com.voting.entity.Candidate;
import com.voting.entity.Vote;
import com.voting.entity.VoterMaster;
import com.voting.repository.CandidateRepository;
import com.voting.repository.VoteRepository;
import com.voting.repository.VoterMasterRepository;
import com.voting.repository.VoterAccountRepository;
import com.voting.entity.VoterAccount;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class VoteService {
    private final VoteRepository voteRepository;
    private final ElectionStatusService electionStatusService;
    private final VoterMasterRepository voterMasterRepository;
    private final CandidateRepository candidateRepository;
    private final VoterAccountRepository voterAccountRepository;

    public VoteService(VoteRepository voteRepository, ElectionStatusService electionStatusService,
            VoterMasterRepository voterMasterRepository, CandidateRepository candidateRepository,
            VoterAccountRepository voterAccountRepository) {
        this.voteRepository = voteRepository;
        this.electionStatusService = electionStatusService;
        this.voterMasterRepository = voterMasterRepository;
        this.candidateRepository = candidateRepository;
        this.voterAccountRepository = voterAccountRepository;
    }

    @Transactional
    public Vote castVote(String authenticatedVoterId, Long candidateId) {
        if (authenticatedVoterId == null || authenticatedVoterId.isBlank()) {
            throw new IllegalArgumentException("Authenticated voter is required.");
        }
        String voterId = authenticatedVoterId.trim().toUpperCase();
        if (!electionStatusService.getStatus()) {
            throw new IllegalStateException("Election is closed.");
        }

        VoterMaster voter = voterMasterRepository.findById(voterId)
                .orElseThrow(() -> new IllegalArgumentException("Voter is not registered in the eligible voter list."));
        if (!voter.isEligible() || voter.getAge() < 18) {
            throw new IllegalArgumentException("Voter is not eligible.");
        }

        VoterAccount account = voterAccountRepository.findByVoterId(voterId);
        if (account == null || !"APPROVED".equalsIgnoreCase(account.getApprovalStatus())) {
            throw new IllegalArgumentException("Only admin-approved voters can vote.");
        }

        if (candidateId == null) {
            throw new IllegalArgumentException("Selected candidate does not exist.");
        }
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new IllegalArgumentException("Selected candidate does not exist."));
        if (candidate.getElectionType() == null || candidate.getElectionType().isBlank()) {
            throw new IllegalStateException("Selected candidate has no election type configured.");
        }

        if (voteRepository.existsByVoterId(voterId)) {
            throw new IllegalStateException("You have already voted.");
        }

        Vote vote = new Vote();
        vote.setVoterId(voterId);
        vote.setCandidateId(candidate.getId());
        vote.setElectionType(candidate.getElectionType().trim());
        try {
            return voteRepository.saveAndFlush(vote);
        } catch (DataIntegrityViolationException duplicate) {
            // The unique database constraint also prevents simultaneous duplicate votes.
            throw new IllegalStateException("You have already voted.");
        }
    }

    public boolean hasVoted(String voterId) {
        return voterId != null && voteRepository.existsByVoterId(voterId.trim().toUpperCase());
    }
}
