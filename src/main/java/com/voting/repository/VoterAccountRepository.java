package com.voting.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.voting.entity.VoterAccount;

public interface VoterAccountRepository
        extends JpaRepository<VoterAccount, Long> {

    VoterAccount findByVoterId(String voterId);

    boolean existsByVoterId(String voterId);

    boolean existsByEmail(String email);

    java.util.List<VoterAccount> findAllByOrderByIdDesc();

    java.util.List<VoterAccount> findAllByApprovalStatusOrderByIdDesc(String approvalStatus);

}