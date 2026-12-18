package com.voting.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.voting.entity.ElectionStatus;
import com.voting.repository.ElectionStatusRepository;

@Service
public class ElectionStatusService {

    private final ElectionStatusRepository repository;

    public ElectionStatusService(ElectionStatusRepository repository) {
        this.repository = repository;
    }

    public boolean getStatus() {
        ElectionStatus status = repository.findById(1L).orElse(null);
        return status != null && status.isOpen();
    }

    @Transactional
    public void updateStatus(boolean open) {
        ElectionStatus status = repository.findById(1L).orElseGet(ElectionStatus::new);
        status.setId(1L);
        status.setOpen(open);
        status.setStatus(open ? "OPEN" : "CLOSED");
        repository.save(status);
    }
}
