package com.voting.controller;

import com.voting.dto.VoterRegistrationDTO;
import com.voting.service.VoterRegistrationAdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/voters")
public class VoterRegistrationAdminController {
    private final VoterRegistrationAdminService service;

    public VoterRegistrationAdminController(VoterRegistrationAdminService service) {
        this.service = service;
    }

    @GetMapping
    public List<VoterRegistrationDTO> list(@RequestParam(required = false) String status) {
        return service.list(status);
    }

    @PutMapping("/{voterId}/approve")
    public ResponseEntity<String> approve(@PathVariable String voterId) {
        service.approve(voterId);
        return ResponseEntity.ok("Voter registration approved.");
    }

    @PutMapping("/{voterId}/reject")
    public ResponseEntity<String> reject(@PathVariable String voterId, @RequestBody Map<String, String> body) {
        service.reject(voterId, body == null ? null : body.get("reason"));
        return ResponseEntity.ok("Voter registration rejected.");
    }
}
