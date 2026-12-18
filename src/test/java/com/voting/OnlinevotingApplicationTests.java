package com.voting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.voting.entity.Vote;
import com.voting.entity.ContactMessage;
import com.voting.dto.SignupRequest;
import com.voting.repository.UserRepository;
import com.voting.repository.VoterAccountRepository;
import com.voting.repository.ContactRepository;
import com.voting.service.SignupService;
import com.voting.service.AuthService;
import com.voting.service.VoterRegistrationAdminService;
import com.voting.service.ContactService;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.voting.entity.VoterMaster;
import com.voting.repository.VoteRepository;
import com.voting.repository.VoterMasterRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
class OnlinevotingApplicationTests {
    @Autowired private VoterMasterRepository voterRepository;
    @Autowired private VoteRepository voteRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private VoterAccountRepository accountRepository;
    @Autowired private SignupService signupService;
    @Autowired private AuthService authService;
    @Autowired private VoterRegistrationAdminService voterRegistrationAdminService;
    @Autowired private ContactService contactService;
    @Autowired private ContactRepository contactRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Test
    void contextLoads() { }

    @Test
    @Transactional
    void registrationPersistsToBothUsersAndVoterAccountWithHashedPassword() {
        VoterMaster master = new VoterMaster();
        master.setVoterId("SIGNUPTEST001");
        master.setFullName("Signup Test Voter");
        master.setAge(25);
        master.setEligible(true);
        voterRepository.saveAndFlush(master);

        SignupRequest request = new SignupRequest();
        request.setFullName("Signup Test Voter");
        request.setEmail("signup-test@example.com");
        request.setAge(25);
        request.setVoterId("signuptest001");
        request.setPassword("StrongPass123!");

        assertTrue(signupService.signup(request).startsWith("Registration successful!"));
        assertNotNull(userRepository.findByVoterId("SIGNUPTEST001"));
        assertNotNull(accountRepository.findByVoterId("SIGNUPTEST001"));
        assertEquals("PENDING", accountRepository.findByVoterId("SIGNUPTEST001").getApprovalStatus());
        assertEquals("Your account is waiting for admin approval.",
                authService.loginError("SIGNUPTEST001", "StrongPass123!"));
        voterRegistrationAdminService.approve("SIGNUPTEST001");
        assertEquals("APPROVED", accountRepository.findByVoterId("SIGNUPTEST001").getApprovalStatus());
        assertTrue(authService.loginError("SIGNUPTEST001", "StrongPass123!") == null);
        assertTrue(passwordEncoder.matches("StrongPass123!", userRepository.findByVoterId("SIGNUPTEST001").getPassword()));
        assertTrue(passwordEncoder.matches("StrongPass123!", accountRepository.findByVoterId("SIGNUPTEST001").getPasswordHash()));
        assertFalse("StrongPass123!".equals(userRepository.findByVoterId("SIGNUPTEST001").getPassword()));
    }

    @Test
    @Transactional
    void brandNewVoterCanRegisterBeforeAdminApproval() {
        SignupRequest request = new SignupRequest();
        request.setFullName("Brand New Voter");
        request.setEmail("brand-new-voter@example.com");
        request.setAge(26);
        request.setVoterId("SIGNUPTEST002");
        request.setPassword("StrongPass123!");
        assertTrue(signupService.signup(request).startsWith("Registration successful!"));
        assertEquals("PENDING", accountRepository.findByVoterId("SIGNUPTEST002").getApprovalStatus());
        assertNotNull(userRepository.findByVoterId("SIGNUPTEST002"));
        assertTrue(voterRepository.findById("SIGNUPTEST002").isEmpty());
        assertEquals("Your account is waiting for admin approval.", authService.loginError("SIGNUPTEST002", "StrongPass123!"));
        voterRegistrationAdminService.approve("SIGNUPTEST002");
        assertEquals("APPROVED", accountRepository.findByVoterId("SIGNUPTEST002").getApprovalStatus());
        assertTrue(voterRepository.findById("SIGNUPTEST002").orElseThrow().isEligible());
        assertEquals(null, authService.loginError("SIGNUPTEST002", "StrongPass123!"));
    }

    @Test
    @Transactional
    void rejectedRegistrationCannotLoginAndRetainsReason() {
        VoterMaster master = new VoterMaster();
        master.setVoterId("SIGNUPTEST003");
        master.setFullName("Rejected Test Voter");
        master.setAge(30);
        master.setEligible(true);
        voterRepository.saveAndFlush(master);

        SignupRequest request = new SignupRequest();
        request.setFullName("Rejected Test Voter");
        request.setEmail("signup-test3@example.com");
        request.setAge(30);
        request.setVoterId("SIGNUPTEST003");
        request.setPassword("StrongPass123!");
        signupService.signup(request);

        voterRegistrationAdminService.reject("SIGNUPTEST003", "Details could not be verified");
        assertEquals("REJECTED", accountRepository.findByVoterId("SIGNUPTEST003").getApprovalStatus());
        assertEquals("Your registration has been rejected. Reason: Details could not be verified",
                authService.loginError("SIGNUPTEST003", "StrongPass123!"));
    }

    @Test
    @Transactional
    void contactMessagePersistsAllSubmittedFields() {
        ContactMessage message = new ContactMessage();
        message.setName(" Test User ");
        message.setEmail("TEST@example.com");
        message.setSubject(" Test subject ");
        message.setMessage(" Test message body ");
        ContactMessage saved = contactService.save(message);

        assertNotNull(saved.getId());
        ContactMessage loaded = contactRepository.findById(saved.getId()).orElseThrow();
        assertEquals("Test User", loaded.getName());
        assertEquals("test@example.com", loaded.getEmail());
        assertEquals("Test subject", loaded.getSubject());
        assertEquals("Test message body", loaded.getMessage());
    }

    @Test
    @Transactional
    void pendingVotersEqualsEligibleVotersMinusEligibleVotersWhoVoted() {
        VoterMaster first = new VoterMaster();
        first.setVoterId("TESTVOTER001"); first.setFullName("Test One"); first.setAge(25); first.setEligible(true);
        voterRepository.save(first);
        VoterMaster second = new VoterMaster();
        second.setVoterId("TESTVOTER002"); second.setFullName("Test Two"); second.setAge(30); second.setEligible(true);
        voterRepository.save(second);
        VoterMaster notEligible = new VoterMaster();
        notEligible.setVoterId("TESTVOTER003"); notEligible.setFullName("Test Three"); notEligible.setAge(16); notEligible.setEligible(false);
        voterRepository.save(notEligible);

        Vote vote = new Vote();
        vote.setVoterId("TESTVOTER001");
        vote.setCandidateId(1L);
        vote.setElectionType("TEST ELECTION");
        voteRepository.saveAndFlush(vote);

        assertEquals(2L, voterRepository.countByEligibleTrue());
        assertEquals(1L, voteRepository.countDistinctEligibleVotersWhoVoted());
        assertEquals(1L, voterRepository.countByEligibleTrue() - voteRepository.countDistinctEligibleVotersWhoVoted());
    }
}
