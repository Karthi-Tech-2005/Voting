package com.voting.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.voting.dto.ResultDTO;
import com.voting.entity.Candidate;
import com.voting.repository.CandidateRepository;
import com.voting.repository.VoteRepository;

@Service
public class ResultService {

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private VoteRepository voteRepository;

    public List<ResultDTO> getResults() {

        List<ResultDTO> list = new ArrayList<>();

        long totalVotes = voteRepository.getTotalVotes();

        List<Candidate> candidates = candidateRepository.findAll();

        for (Candidate c : candidates) {

            long votes = voteRepository.countVotes(c.getId());

            double percentage = 0;

            if (totalVotes > 0) {
                percentage = (votes * 100.0) / totalVotes;
            }

            list.add(new ResultDTO(
                    c.getId(),
                    c.getCandidateName(),
                    c.getPartyName(),
                    c.getSymbol(),
                    c.getPhoto(),
                    votes,
                    percentage));
        }

        return list;
    }
}