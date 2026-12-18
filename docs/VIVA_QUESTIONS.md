# External Viva Preparation: Questions and Model Answers

1. **What is the objective of your project?**  
   To demonstrate a web-based voting workflow with voter authentication, eligibility checks, election status, one-vote-only enforcement, and result reporting.

2. **Why did you choose Spring Boot?**  
   It provides a structured Java application framework, dependency injection, REST APIs, and integration with Spring Security and Spring Data JPA.

3. **What is the role of MySQL?**  
   It persists voter accounts, eligible voter records, candidates, votes, election status, and related data.

4. **What is MVC/layered architecture?**  
   Controllers handle HTTP requests, services implement business rules, repositories access persistence, and entities represent stored data.

5. **Why hash passwords?**  
   A one-way password hash reduces the impact of a database leak. This project uses BCrypt rather than storing raw passwords.

6. **What is authentication vs authorization?**  
   Authentication identifies the user; authorization decides which actions that user is permitted to perform.

7. **Why should voter identity come from the server session?**  
   Client-supplied IDs can be changed. The backend must associate a vote with the authenticated principal/session.

8. **How do you prevent duplicate voting?**  
   Apply service-level checks and database uniqueness/transaction protections. The exact implementation must be verified under concurrent requests.

9. **What is a transaction?**  
   A group of database operations treated atomically; if an operation fails, the transaction can roll back instead of leaving partial state.

10. **What is CSRF?**  
    Cross-Site Request Forgery tricks a browser into sending an authenticated request. CSRF tokens and appropriate cookie/session configuration help defend state-changing endpoints.

11. **What is CORS?**  
    A browser policy controlling which origins can make cross-origin requests. It is not a replacement for authentication or authorization.

12. **What is JPA?**  
    Java Persistence API concepts map Java entity objects to relational database records; Spring Data JPA provides repository abstractions.

13. **What is BCrypt?**  
    A password hashing function designed to be slow and salted, making offline password guessing more expensive.

14. **How do you test the application?**  
    Run automated tests, import a clean database, test valid and invalid signup/login, election open/close, duplicate and concurrent voting, role restrictions, results, and frontend integration.

15. **What happens if the election is closed?**  
    The server must reject vote submission and leave the vote table unchanged.

16. **How do you validate the results?**  
    Compare the displayed aggregate with the stored vote records and independently query the database during testing.

17. **What are the limitations?**  
    It is an academic demo and not certified for real elections; it needs independent threat modeling, audit trails, privacy review, deployment hardening, and legal compliance.

18. **What is the difference between unit and integration tests?**  
    Unit tests isolate a small unit; integration tests verify collaboration between components such as the application, database, and HTTP layer.

19. **Why use environment variables for credentials?**  
    They keep environment-specific secrets out of committed source code and allow different credentials per machine.

20. **What future enhancements are possible?**  
    Audit logging, stronger identity proofing, accessibility testing, election scheduling, independent security review, and monitored deployment—only after defining privacy and threat requirements.

## Viva honesty tip
Describe what the code actually implements and what you personally tested. Do not claim blockchain, biometric verification, end-to-end verifiability, or production-grade election security unless those features are genuinely implemented and independently verified.
