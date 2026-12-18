package com.voting.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.voting.entity.Winner;

public interface WinnerRepository extends JpaRepository<Winner, Long> {

}