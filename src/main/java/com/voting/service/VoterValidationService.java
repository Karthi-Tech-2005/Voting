package com.voting.service;

import com.voting.entity.VoterMaster;

import com.voting.repository.VoterMasterRepository;

import org.springframework.stereotype.Service;

@Service
public class VoterValidationService {

    private final VoterMasterRepository voterRepository;


    public VoterValidationService(
            VoterMasterRepository voterRepository) {

        this.voterRepository =
                voterRepository;
    }


    public boolean validateVoter(String voterId) {

        if (voterId == null ||
            voterId.trim().isEmpty()) {

            return false;
        }


        voterId =
            voterId
                .trim()
                .toUpperCase();


        // Format check

        if (!voterId.matches(
                "[A-Z0-9]{4,20}")) {

            return false;
        }


        // Database check

        VoterMaster voter =
            voterRepository
                .findById(voterId)
                .orElse(null);


        if (voter == null) {

            return false;
        }


        // Eligibility check

        return voter.isEligible() && voter.getAge() >= 18;
    }
}