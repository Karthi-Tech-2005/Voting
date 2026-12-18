package com.voting.service;
import com.voting.dto.SignupRequest;import com.voting.entity.User;import com.voting.entity.VoterAccount;import com.voting.repository.UserRepository;import com.voting.repository.VoterAccountRepository;import com.voting.repository.VoterMasterRepository;import org.springframework.security.crypto.password.PasswordEncoder;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
@Service public class SignupService {
 private final VoterAccountRepository accountRepository; private final UserRepository userRepository; private final PasswordEncoder passwordEncoder;
 public SignupService(VoterMasterRepository voterRepository,VoterAccountRepository accountRepository,UserRepository userRepository,PasswordEncoder passwordEncoder){this.accountRepository=accountRepository;this.userRepository=userRepository;this.passwordEncoder=passwordEncoder;}
 @Transactional public String signup(SignupRequest request){
  if(request==null)return "Invalid request";
  if(blank(request.getVoterId())||blank(request.getPassword())||blank(request.getEmail())||blank(request.getFullName())||request.getAge()==null)return "Name, email, age, voter ID, and password are required";
  String voterId=request.getVoterId().trim().toUpperCase(),email=request.getEmail().trim().toLowerCase(),fullName=request.getFullName().trim(),password=request.getPassword();Integer age=request.getAge();
  if(!voterId.matches("[A-Z0-9]{4,20}"))return "Voter ID format is invalid";
  if(!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))return "A valid email address is required";
  if(fullName.length()<3||fullName.length()>255)return "Full name must contain 3 to 255 characters";
  if(age<18||age>120)return "Voter must be at least 18 years old";
  if(password.length()<8)return "Password must contain at least 8 characters";
  if(accountRepository.existsByVoterId(voterId)||userRepository.findByVoterId(voterId)!=null)return "Voter already registered";
  if(accountRepository.existsByEmail(email)||userRepository.findByEmail(email)!=null)return "Email already registered";
  String hash=passwordEncoder.encode(password);VoterAccount account=new VoterAccount();account.setVoterId(voterId);account.setEmail(email);account.setPasswordHash(hash);account.setApprovalStatus("PENDING");account.setRejectionReason(null);accountRepository.saveAndFlush(account);
  User user=new User();user.setVoterId(voterId);user.setEmail(email);user.setFullName(fullName);user.setAge(age);user.setPassword(hash);userRepository.saveAndFlush(user);
  return "Registration successful! Your account is waiting for admin verification and approval.";
 }
 private boolean blank(String s){return s==null||s.isBlank();}
}