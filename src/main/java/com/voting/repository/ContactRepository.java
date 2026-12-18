package com.voting.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.voting.entity.ContactMessage;

public interface ContactRepository
extends JpaRepository<ContactMessage,Long>{

}