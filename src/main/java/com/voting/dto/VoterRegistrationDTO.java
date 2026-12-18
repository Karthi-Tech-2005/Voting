package com.voting.dto;

public record VoterRegistrationDTO(
        String voterId,
        String fullName,
        String email,
        int age,
        boolean eligible,
        String approvalStatus,
        String rejectionReason) {
}
