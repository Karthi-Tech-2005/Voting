package com.voting.repository;

import com.voting.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VoteRepository extends JpaRepository<Vote, Long> {
    Vote findByVoterId(String voterId);
    boolean existsByVoterId(String voterId);
    @Query("SELECT COUNT(v) FROM Vote v") long getTotalVotes();
    @Query("SELECT COUNT(v) FROM Vote v WHERE v.candidateId = :candidateId")
    long countVotes(@Param("candidateId") Long candidateId);
    @Query("SELECT COUNT(DISTINCT v.voterId) FROM Vote v, VoterMaster vm WHERE UPPER(v.voterId) = UPPER(vm.voterId) AND vm.eligible = true")
    long countDistinctEligibleVotersWhoVoted();
}
