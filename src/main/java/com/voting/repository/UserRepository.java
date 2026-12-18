package com.voting.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.voting.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmail(String email);

    User findByVoterId(String voterId);

}