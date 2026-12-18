package com.voting.controller;

import java.util.List;

import com.voting.dto.LoginRequest;
import com.voting.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthService authService;
    private final SecurityContextRepository contextRepository;

    public AuthController(AuthService authService, SecurityContextRepository contextRepository) {
        this.authService = authService;
        this.contextRepository = contextRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest request,
            HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        if (request == null || request.getVoterId() == null || request.getPassword() == null
                || request.getVoterId().isBlank() || request.getPassword().isBlank()) {
            return ResponseEntity.badRequest().body("Voter ID and password are required");
        }
        String voterId = request.getVoterId().trim().toUpperCase();
        String loginError = authService.loginError(voterId, request.getPassword());
        if (loginError != null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(loginError);
        }
        establishSession(httpRequest, httpResponse, voterId, "ROLE_VOTER");
        return ResponseEntity.ok("Login Successful");
    }

    private void establishSession(HttpServletRequest request, HttpServletResponse response,
            String principal, String role) {
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) oldSession.invalidate();
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null,
                        List.of(new SimpleGrantedAuthority(role)));
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        contextRepository.saveContext(context, request, response);
        request.getSession(true).setAttribute("voterId", role.equals("ROLE_VOTER") ? principal : null);
    }
}
