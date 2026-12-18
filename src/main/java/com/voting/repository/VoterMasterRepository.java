package com.voting.repository;

import com.voting.entity.VoterMaster;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoterMasterRepository extends JpaRepository<VoterMaster, String> {

    long countByEligibleTrue();
}
