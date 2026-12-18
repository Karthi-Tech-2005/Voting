package com.voting.service;

import java.util.List;
import com.voting.entity.Candidate;
import com.voting.repository.CandidateRepository;
import org.springframework.stereotype.Service;

@Service
public class CandidateService {
    private final CandidateRepository repository;
    public CandidateService(CandidateRepository repository) { this.repository = repository; }
    public Candidate addCandidate(Candidate candidate) {
        validate(candidate);
        candidate.setId(null);
        normalize(candidate);
        return repository.saveAndFlush(candidate);
    }
    public List<Candidate> getAllCandidates() { return repository.findAll(); }
    public Candidate getCandidate(Long id) { return repository.findById(id).orElse(null); }
    public Candidate updateCandidate(Candidate candidate) {
        validate(candidate);
        if (candidate.getId() == null || !repository.existsById(candidate.getId()))
            throw new IllegalArgumentException("Candidate not found.");
        normalize(candidate);
        return repository.saveAndFlush(candidate);
    }
    public void deleteCandidate(Long id) {
        if (!repository.existsById(id)) throw new IllegalArgumentException("Candidate not found.");
        repository.deleteById(id);
    }
    private void validate(Candidate c) {
        if (c == null || blank(c.getCandidateName()) || blank(c.getPartyName()) || blank(c.getSymbol())
                || blank(c.getPhoto()) || blank(c.getElectionType()))
            throw new IllegalArgumentException("All candidate fields are required.");
    }
    private void normalize(Candidate c) {
        c.setCandidateName(c.getCandidateName().trim());
        c.setPartyName(c.getPartyName().trim());
        c.setSymbol(c.getSymbol().trim());
        c.setPhoto(c.getPhoto().trim());
        c.setElectionType(c.getElectionType().trim());
    }
    private boolean blank(String value) { return value == null || value.isBlank(); }
}
