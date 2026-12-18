# API Reference / Endpoint Inventory

The controllers under `src/main/java/com/voting/controller/` are the source of truth for exact route paths, HTTP methods, request DTOs, and response shapes. Use this file as an inventory guide, then confirm every path from controller annotations before submitting a formal API contract.

| Area | Controller | Purpose | Authorization to verify |
|---|---|---|---|
| Authentication | `AuthController`, `SignupController` | Voter signup/login | Public entry routes; validate session handling |
| Session / CSRF | `SessionController`, `CsrfController` | Current session and CSRF token | CSRF/session policy |
| Voter validation | `VoterValidationController` | Validate voter eligibility | Public validation must not expose excessive personal data |
| Voting | `VoteController` | Submit vote / vote-related workflow | Authenticated eligible voter; election open |
| Candidate management | `CandidateController` | Candidate operations | Admin-only mutations; confirm read access policy |
| Election status | `ElectionStatusController` | Read/change election status | Admin-only changes |
| Results | `ResultController`, `WinnerController` | Result tally and winner | Apply publication rules and avoid premature disclosure if not intended |
| Dashboard | `DashboardController` | Dashboard counts | Admin-only data where appropriate |
| Admin | `AdminController` | Admin login/management | Strict admin role checks |
| Contact | `ContactController` | Contact form | Validate and rate-limit if exposed publicly |

## Documentation procedure
For each endpoint, record: method, path, authentication requirement, role requirement, CSRF requirement, request example, success status/body, validation error, unauthorized response, and a test case. Do not infer exact URLs from controller class names alone.


## Updated session and vote-status response contracts

### `GET /api/session` (authenticated voter or admin)

Voter response fields: `role`, `voterId`, `fullName`, `approvalStatus`, `eligible`, `hasVoted`. Admin response fields include `role` and `username`. No password, password hash, email, or selected candidate is returned. Voter identity is derived from the authenticated Spring Security principal, not a client-supplied voter ID.

### `POST /api/vote` (authenticated voter; CSRF required)

Request body: `{"candidateId": 123}`. The server obtains the voter ID from the authenticated HTTP session. A client-supplied voter ID is not accepted as the identity source.

### `GET /api/vote/status` (authenticated voter)

Returns `{"hasVoted": true, "message": "Your participation is recorded."}` or the corresponding not-yet-voted status. It does not return a candidate ID or ballot selection. The compatibility route `GET /api/vote/{voterId}` has also been restricted to the signed-in voter's own ID and returns participation status only.

**Privacy limitation:** the legacy database table still stores `voter_id` and `candidate_id` in the same vote row. These response changes prevent the voter-facing API from disclosing the selection, but do not provide database-level ballot secrecy.
