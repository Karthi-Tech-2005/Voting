package com.voting.dto;

/** Reveals participation only, never the candidate selected by the voter. */
public record VoteStatusResponse(boolean hasVoted, String message) {
}
