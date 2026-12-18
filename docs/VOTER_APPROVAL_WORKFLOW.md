# Voter Registration Approval Workflow

## Registration

The existing Spring Boot registration endpoint (`POST /api/signup`) continues to use
`voter_master` as the trusted voter identity source. It validates the voter ID format,
email format, name and age against the official voter record, the minimum voting age
(18), eligibility, duplicate voter ID/email, and password length. Passwords remain
BCrypt-hashed and the existing `voter_account` and legacy `users` records are written
within one transaction.

New `voter_account` rows are created with `approval_status = 'PENDING'` and no rejection
reason. The registration page displays:

> Registration successful! Your account is waiting for admin verification and approval.

## Admin review

After admin login, the dashboard's **Voter Registration Validation** section lists
registrations and supports filtering by PENDING, APPROVED, and REJECTED. It displays
voter ID, official name, email, age, eligibility, status, and rejection reason.

- `PUT /api/admin/voters/{voterId}/approve` approves a voter only when the official
  voter record exists and is eligible and age 18 or above.
- `PUT /api/admin/voters/{voterId}/reject` requires a non-empty reason (maximum 1000
  characters), saves it, and sets status to REJECTED.

These endpoints and the listing endpoint are protected by `ROLE_ADMIN`.

## Login and voting

`POST /api/login` verifies the password and then checks the registration status and
official eligibility. Pending and rejected registrations receive their respective
messages; an approved but ineligible account is denied. Only APPROVED and eligible
accounts receive a voter session.

The home and voting pages verify the server-side session. `POST /api/vote` is protected
by `ROLE_VOTER`, and `VoteService` rechecks both official eligibility and APPROVED
registration status before saving. The existing unique vote constraint and duplicate
vote check remain in place.

## Database

For an existing database, back it up and apply
`database/migrations/V5__voter_registration_approval.sql` once before starting the app.
Existing registered accounts are marked APPROVED by the migration to avoid interrupting
previously working accounts; new registrations are explicitly created as PENDING.

For a fresh database created from `database/online_voting.sql`, the approval columns and
index are already included. Do not also run V5 on that fresh schema.

The application uses `spring.jpa.hibernate.ddl-auto=validate`, so the schema migration
must be applied before starting the application.
