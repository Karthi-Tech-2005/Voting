package com.voting.dto;

public class ResultDTO {

    private Long id;
    private String candidateName;
    private String partyName;
    private String symbol;
    private String photo;
    private long totalVotes;
    private double percentage;

    public ResultDTO() {
    }

    public ResultDTO(Long id, String candidateName, String partyName,
                     String symbol, String photo,
                     long totalVotes, double percentage) {

        this.id = id;
        this.candidateName = candidateName;
        this.partyName = partyName;
        this.symbol = symbol;
        this.photo = photo;
        this.totalVotes = totalVotes;
        this.percentage = percentage;
    }

    public Long getId() { return id; }
    public String getCandidateName() { return candidateName; }
    public String getPartyName() { return partyName; }
    public String getSymbol() { return symbol; }
    public String getPhoto() { return photo; }
    public long getTotalVotes() { return totalVotes; }
    public double getPercentage() { return percentage; }
}