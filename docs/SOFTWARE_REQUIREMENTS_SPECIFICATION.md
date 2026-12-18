# Software Requirements Specification (SRS)
## Online Voting System

**Project type:** Academic demonstration project  
**Technology:** Java 21, Spring Boot, Spring Security, Spring Data JPA, MySQL 8, HTML, CSS, JavaScript  
**Document status:** Project documentation draft; validate against the final running build before submission.

## 1. Purpose
The system demonstrates a web-based voting workflow in which eligible voters register and authenticate, review candidates, cast a vote while an election is open, and view permitted results. Administrators can manage election-related data and election status.

## 2. Scope and limitations
This is a college/demo implementation. It is not certified for public, governmental, or legally binding elections. Real election deployment requires independent security, privacy, accessibility, operational, auditability, and legal reviews.

## 3. User classes
- **Voter:** registers using an eligible voter ID, logs in, views candidates/election status, casts a vote once, and checks result pages made available by the application.
- **Administrator:** authenticates separately, manages supported candidate/election functions, and reviews dashboard/results.
- **Developer/tester:** configures the database, launches services, and validates the workflows.

## 4. Functional requirements
- FR-01: The system shall accept voter registration data and validate required fields.
- FR-02: The system shall authenticate registered voters and administrators.
- FR-03: Passwords shall be stored as hashes using BCrypt, not plaintext.
- FR-04: The backend shall derive the authenticated voter identity from the server-side session, not trust a voter ID supplied with a vote request.
- FR-05: Only eligible voters may cast a vote.
- FR-06: Voting shall be rejected when the election is closed.
- FR-07: A voter shall not be able to cast more than one vote in the same election.
- FR-08: Authorized administrators shall manage candidate/election functions exposed by the application.
- FR-09: The application shall expose results and winner information through the implemented endpoints/pages.
- FR-10: The UI shall present validation feedback and status/error messages.
- FR-11: Contact messages and dashboard counts shall be handled by the implemented services/controllers.

## 5. Non-functional requirements
- Security: Spring Security sessions, role checks, BCrypt, CSRF handling, restricted local-development CORS.
- Integrity: service-level checks and database constraints should prevent invalid/duplicate votes.
- Maintainability: layered controller/service/repository/entity structure.
- Portability: local development on Windows with JDK 21, MySQL 8, and Maven Wrapper.
- Usability: pages should be navigable in a desktop browser; responsive behavior should be verified on mobile.
- Testability: automated tests plus manual integration checks against a fresh MySQL database.

## 6. Assumptions and dependencies
- MySQL is installed and running locally.
- A fresh `online_voting` database is used for the included SQL dump.
- JDK 21 is installed and the Maven Wrapper can obtain the configured Maven distribution.
- Frontend is served via VS Code Live Server on an allowed local origin, not opened using `file://`.

## 7. Acceptance criteria
The project is ready for demonstration when `mvnw.cmd clean verify` succeeds, the application starts against a fresh database, voter registration/login works, an eligible voter can vote only once during an open election, closed elections reject votes, admin-only endpoints reject voter sessions, and the result pages match stored votes. Record actual results in `TEST_RESULTS.md`; do not mark unrun tests as passed.
