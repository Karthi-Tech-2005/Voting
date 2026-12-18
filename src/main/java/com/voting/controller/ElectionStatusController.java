package com.voting.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.voting.service.ElectionStatusService;

@RestController
@RequestMapping("/api/election")
public class ElectionStatusController {

    @Autowired
    private ElectionStatusService service;

    @GetMapping("/status")
    public boolean getStatus() {

        return service.getStatus();

    }

    @PostMapping("/open")
    public String openElection() {

        service.updateStatus(true);

        return "Election Opened";

    }

    @PostMapping("/close")
    public String closeElection() {

        service.updateStatus(false);

        return "Election Closed";

    }

}