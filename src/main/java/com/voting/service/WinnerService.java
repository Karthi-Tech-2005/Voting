package com.voting.service;

import java.util.List;
import java.time.LocalDateTime;
import com.voting.entity.Candidate;
import com.voting.entity.Winner;
import com.voting.repository.CandidateRepository;
import com.voting.repository.WinnerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WinnerService {
    private final WinnerRepository winnerRepository;
    private final CandidateRepository candidateRepository;
    private final ElectionStatusService electionStatusService;

    public WinnerService(WinnerRepository winnerRepository, CandidateRepository candidateRepository,
            ElectionStatusService electionStatusService) {
        this.winnerRepository = winnerRepository;
        this.candidateRepository = candidateRepository;
        this.electionStatusService = electionStatusService;
    }

    @Transactional
    public Winner saveWinner(Winner winner) {
        if (electionStatusService.getStatus()) throw new IllegalStateException("Close the election before announcing the winner.");
        if (winner == null || winner.getCandidateId() == null) throw new IllegalArgumentException("Select a candidate.");
        Candidate candidate = candidateRepository.findById(winner.getCandidateId())
                .orElseThrow(() -> new IllegalArgumentException("Selected candidate does not exist."));
        winnerRepository.deleteAllInBatch();
        Winner saved = new Winner();
        saved.setCandidateId(candidate.getId());
        saved.setAnnouncementDate(LocalDateTime.now());
        return winnerRepository.save(saved);
    }

    public Winner getWinner() {
        List<Winner> list = winnerRepository.findAll();
        return list.isEmpty() ? null : list.get(0);
    }
}
