package com.voting.dto;

public class WinnerResponse {

    private String candidateName;
    private String partyName;
    private Long totalVotes;

    public WinnerResponse() {
    }

    public WinnerResponse(String candidateName,
                          String partyName,
                          Long totalVotes) {
        this.candidateName = candidateName;
        this.partyName = partyName;
        this.totalVotes = totalVotes;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public String getPartyName() {
        return partyName;
    }

    public void setPartyName(String partyName) {
        this.partyName = partyName;
    }

    public Long getTotalVotes() {
        return totalVotes;
    }

    public void setTotalVotes(Long totalVotes) {
        this.totalVotes = totalVotes;
    }
}