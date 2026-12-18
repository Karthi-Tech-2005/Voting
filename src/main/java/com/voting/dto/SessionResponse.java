package com.voting.dto;

/** Safe summary of the authenticated session; never contains credentials or ballot choice. */
public record SessionResponse(
        String role,
        String username,
        String voterId,
        String fullName,
        String approvalStatus,
        boolean eligible,
        boolean hasVoted) {
}
