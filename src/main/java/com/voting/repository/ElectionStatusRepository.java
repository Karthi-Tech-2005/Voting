package com.voting.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.voting.entity.ElectionStatus;

public interface ElectionStatusRepository extends JpaRepository<ElectionStatus,Long>{

}