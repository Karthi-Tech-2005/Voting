package com.voting.controller;

import com.voting.dto.CastVoteRequest;
import com.voting.dto.VoteStatusResponse;
import com.voting.service.VoteService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class VoteController {
    private final VoteService voteService;
    public VoteController(VoteService voteService) { this.voteService = voteService; }

    @PostMapping("/vote")
    public ResponseEntity<String> vote(@RequestBody(required = false) CastVoteRequest requestVote, HttpSession session) {
        Object sessionVoter = session.getAttribute("voterId");
        if (!(sessionVoter instanceof String voterId))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Please login as a voter.");
        if (requestVote == null || requestVote.candidateId() == null) {
            return ResponseEntity.badRequest().body("A candidate must be selected.");
        }
        try {
            voteService.castVote(voterId, requestVote.candidateId());
            return ResponseEntity.ok("Vote Cast Successfully");
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
        }
    }

    @GetMapping("/vote/status")
    public ResponseEntity<VoteStatusResponse> getOwnVoteStatus(HttpSession session) {
        Object sessionVoter = session.getAttribute("voterId");
        if (!(sessionVoter instanceof String voterId))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        boolean hasVoted = voteService.hasVoted(voterId);
        return ResponseEntity.ok(new VoteStatusResponse(hasVoted,
                hasVoted ? "Your participation is recorded." : "No vote has been recorded for your account."));
    }

    /** Backward-compatible route; returns participation only, not the selected candidate. */
    @GetMapping("/vote/{voterId}")
    public ResponseEntity<VoteStatusResponse> getVoteStatus(@PathVariable String voterId, HttpSession session) {
        Object sessionVoter = session.getAttribute("voterId");
        if (!(sessionVoter instanceof String authenticated) || !authenticated.equalsIgnoreCase(voterId))
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        boolean hasVoted = voteService.hasVoted(authenticated);
        return ResponseEntity.ok(new VoteStatusResponse(hasVoted,
                hasVoted ? "Your participation is recorded." : "No vote has been recorded for your account."));
    }
}
