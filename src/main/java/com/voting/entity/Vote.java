package com.voting.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "votes", uniqueConstraints = @UniqueConstraint(name = "uk_votes_voter_id", columnNames = "voter_id"))
public class Vote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "voter_id", nullable = false, length = 255)
    private String voterId;

    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @Column(name = "election_type", nullable = false, length = 255)
    private String electionType;

    public Vote() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getVoterId() { return voterId; }
    public void setVoterId(String voterId) { this.voterId = voterId; }
    public Long getCandidateId() { return candidateId; }
    public void setCandidateId(Long candidateId) { this.candidateId = candidateId; }
    public String getElectionType() { return electionType; }
    public void setElectionType(String electionType) { this.electionType = electionType; }
}
