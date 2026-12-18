package com.voting.controller;

import com.voting.service.VoterValidationService;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/voter")
public class VoterValidationController {


    private final VoterValidationService service;


    public VoterValidationController(
            VoterValidationService service) {

        this.service = service;
    }


    @GetMapping("/validate/{voterId}")
    public Map<String, Object> validateVoter(
            @PathVariable String voterId) {


        boolean valid =
            service.validateVoter(voterId);


        return Map.of(
            "valid",
            valid
        );
    }
}