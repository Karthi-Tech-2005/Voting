# Online Voting System — Project Report Content

> Replace the bracketed student/institution fields, add your own screenshots and supervisor details, and confirm all implementation claims against the final running build before submission.

## Title page
**ONLINE VOTING SYSTEM**  
A project report submitted in partial fulfilment of the requirements for the degree of Bachelor of Technology in Information Technology.  
Submitted by: [Student Name / Register Number]  
Department: Information Technology  
Institution: [College Name]  
Guide: [Guide Name]  
Academic year: [Year]

## Certificate / declaration / acknowledgement
Use your institution's prescribed wording and have the guide/department approve it. Do not fabricate signatures or certificates.

## Abstract
The Online Voting System is an academic web application designed to demonstrate an electronic voting workflow. It combines a browser-based frontend with a Java Spring Boot backend and a MySQL relational database. The system supports voter registration and authentication, eligible-voter validation, candidate and election-related operations, vote submission, and result presentation. Spring Security is used for session-based security controls and BCrypt password hashing. Business rules are implemented in service classes, while Spring Data JPA provides database access. The project aims to illustrate layered application design, database integrity, validation, and testing practices. The implementation is a demonstration system and is not certified for public or legally binding elections. Before deployment beyond a controlled academic environment, it would require independent security, privacy, accessibility, operational, and legal assessment.

## Chapter 1 — Introduction
Manual voting can involve paper handling, manual counting, and delayed result aggregation. A web-based academic prototype provides an opportunity to study authentication, data persistence, transaction handling, and result calculation in a familiar software engineering context. The project scope is intentionally limited to a controlled demonstration.

### Objectives
- Provide a web interface for voters and administrators.
- Validate voter eligibility before account creation/voting.
- Store application records in a relational database.
- Enforce election status and one-vote-only rules on the backend.
- Display aggregate results and support administrator workflows.
- Demonstrate layered architecture and test planning.

### Scope
The project covers local development and demonstration workflows. It does not provide certified voter identity proofing, cryptographic end-to-end verifiability, independent election audits, or production operational guarantees.

## Chapter 2 — Existing and proposed systems
### Existing/manual process
A paper-based process may require physical voter lists, manual ballot handling, manual counting, and additional time to publish results. These are general process limitations, not a claim that every existing election system has them.

### Proposed academic system
The prototype centralizes voter-account workflow, election status, candidate information, vote persistence, and result aggregation in a web application. Server-side checks are required for all security-critical operations.

## Chapter 3 — Requirements analysis
### Hardware/software
- Windows 10/11 development machine
- JDK 21
- MySQL 8.x
- VS Code and Live Server
- Spring Boot, Spring Security, Spring Data JPA, Maven Wrapper
- Modern browser

### Functional requirements
Registration, login/logout, eligibility validation, candidate/election operations, vote submission, duplicate-vote prevention, result/winner display, dashboard counts, and contact message handling, according to implemented routes.

### Non-functional requirements
Security, integrity, maintainability, usability, testability, and reproducible local setup. Actual response time, load capacity, accessibility compliance, and penetration resistance must be measured rather than assumed.

## Chapter 4 — System design
### Architecture
Browser frontend → HTTP API → Spring Security → controllers → services → repositories → MySQL. Authentication/authorization must be enforced server-side; frontend state is not a security boundary.

### Modules
1. Authentication and session management
2. Voter eligibility and signup
3. Candidate management
4. Election status management
5. Vote submission and integrity checks
6. Results and winner display
7. Dashboard and contact form

### Database design
The schema includes voter identity/eligibility data, accounts, candidates, votes, election status, winners, and contact messages. Add the exact ER diagram generated from the final SQL schema and explain each relationship. Record primary keys, foreign keys, uniqueness constraints, and nullability.

## Chapter 5 — Implementation
The backend is written in Java using Spring Boot. Controllers map requests to services, services apply business rules, repositories interact with the database, and JPA entities represent persisted records. Spring Security manages security configuration and BCrypt is used for password hashing. The frontend uses HTML, CSS, and JavaScript to call the backend API. Include screenshots of the actual working pages and short code excerpts from the final source, not screenshots from mockups.

## Chapter 6 — Testing and results
Testing must cover clean database setup, application startup, voter signup/login, invalid credentials, eligibility, admin access restrictions, election open/close, successful voting, repeat vote rejection, concurrent voting, result aggregation, logout, and frontend/API integration. Insert a table of actual results and evidence. Do not mark tests as passed until run. Include command output and screenshots.

## Chapter 7 — Security, limitations, and future scope
Security controls include password hashing, session authentication, role checks, CSRF and CORS configuration. Their effectiveness depends on correct deployment and test coverage. Limitations include lack of independent certification and the need for broader auditability/privacy design. Future scope can include audit logging, accessibility improvements, election scheduling, monitoring, and independent security assessment. Do not describe unimplemented blockchain or biometric features as existing features.

## Chapter 8 — Conclusion
The project demonstrates the integration of a Java web backend, relational persistence, browser frontend, and security-related application controls. Its educational value lies in applying software engineering principles to a voting workflow. The project should only be described as fully verified after build, integration, and security tests are completed and recorded.

## References
- Official Spring Boot documentation: https://docs.spring.io/spring-boot/index.html
- Official Spring Security documentation: https://docs.spring.io/spring-security/reference/index.html
- Official Spring Data JPA documentation: https://docs.spring.io/spring-data/jpa/reference/index.html
- MySQL 8.0 Reference Manual: https://dev.mysql.com/doc/refman/8.0/en/
- Java documentation: https://docs.oracle.com/en/java/
