package com.voting.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "election_status")
public class ElectionStatus {

    @Id
    private Long id;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "open", nullable = false)
    private boolean open;

    public ElectionStatus() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isOpen() { return open; }
    public void setOpen(boolean open) { this.open = open; }
}
