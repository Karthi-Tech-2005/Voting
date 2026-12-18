package com.voting.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.voting.entity.Candidate;
import com.voting.service.CandidateService;

@RestController
@RequestMapping("/api")
public class CandidateController {

    @Autowired
    private CandidateService candidateService;

    // Add Candidate
    @PostMapping("/candidate")
    public Candidate addCandidate(@RequestBody Candidate candidate) {
        return candidateService.addCandidate(candidate);
    }

    // Get All Candidates
    @GetMapping("/candidates")
    public List<Candidate> getCandidates() {
        return candidateService.getAllCandidates();
    }

    // Get Candidate By ID
    @GetMapping("/candidate/{id}")
    public Candidate getCandidate(@PathVariable Long id) {
        return candidateService.getCandidate(id);
    }

    // Update Candidate
    @PutMapping("/candidate/{id}")
    public Candidate updateCandidate(@PathVariable Long id,
                                     @RequestBody Candidate candidate) {

        candidate.setId(id);

        return candidateService.updateCandidate(candidate);
    }

    // Delete Candidate
    @DeleteMapping("/candidate/{id}")
    public String deleteCandidate(@PathVariable Long id) {

        candidateService.deleteCandidate(id);

        return "Candidate Deleted Successfully";
    }

}