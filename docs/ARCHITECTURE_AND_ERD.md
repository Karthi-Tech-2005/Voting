# Architecture and Data Model

## High-level architecture

```mermaid
flowchart TD
  V[Voter browser] --> UI[HTML / CSS / JavaScript frontend]
  A[Admin browser] --> UI
  UI -->|HTTP API, session cookie, CSRF token| SEC[Spring Security]
  SEC --> C[REST Controllers]
  C --> S[Service layer]
  S --> R[Spring Data JPA repositories]
  R --> DB[(MySQL 8 database)]
```

## Layer responsibilities
- **Frontend:** pages and client-side validation; sends API requests and includes session credentials/CSRF token as required.
- **Security configuration:** authentication context, role restrictions, CSRF and allowed local frontend origins.
- **Controllers:** HTTP request/response mapping; should not contain core voting rules.
- **Services:** voter validation, signup/login, candidate/election operations, vote and result logic.
- **Repositories:** database access through Spring Data JPA.
- **Entities:** persistence mappings for users, admin, voter accounts/master list, candidates, votes, election status, winners, and contact messages.

## Conceptual ER diagram

```mermaid
erDiagram
  VOTER_MASTER ||--o| VOTER_ACCOUNT : eligible_identity
  VOTER_ACCOUNT ||--o{ VOTE : casts
  CANDIDATE ||--o{ VOTE : receives
  ELECTION_STATUS ||--o{ VOTE : governs
  CANDIDATE ||--o{ WINNER : may_be_declared
  VOTER_ACCOUNT {
    long id PK
    string voter_id
    string email
    string password_hash
  }
  VOTER_MASTER {
    long id PK
    string voter_id
  }
  CANDIDATE {
    long id PK
    string name
    string party
  }
  VOTE {
    long id PK
    long voter_id FK
    long candidate_id FK
  }
  ELECTION_STATUS {
    long id PK
    string status
  }
  WINNER {
    long id PK
    long candidate_id FK
  }
```

This is a conceptual view. Confirm exact table/column names and cardinalities against the SQL schema before treating it as a database migration diagram.

## Vote transaction outline
1. Confirm a valid authenticated voter session.
2. Confirm the voter is eligible and election is open.
3. Confirm the candidate exists.
4. Enforce one-vote-only rules at service and database level where schema supports it.
5. Persist the vote in a transaction.
6. Return a success response only after persistence succeeds.

## Security boundary
The browser is untrusted. Do not authorize operations based on values held only in JavaScript or `localStorage`. The backend must authorize every protected request. Avoid logging passwords, session identifiers, or sensitive voter information.
