# Release readiness and verification

This is an educational local-development project, not a certified or production-ready public-election platform. A ZIP alone cannot be honestly labelled “10/10” without running the application against the target database and verifying every UI/API flow.

## Fixes in this package

- Vote rows map and populate `election_type` from the selected candidate.
- Election state writes both `open` and `status` (`OPEN`/`CLOSED`).
- Winner announcements explicitly persist `announcement_date` and return it in the entity response.
- Admin bootstrap will not create a second admin when any admin account already exists. It does not reset existing passwords or delete existing accounts.
- The test that inserts a vote now supplies the required election type.
- Application secrets are supplied at runtime instead of hard-coded in `application.properties`.

## Before using the ZIP

1. Back up any existing database.
2. For an existing database, review and run `database/migrations/V3__vote_election_type_and_status.sql`; inspect the SELECT output and resolve any votes with no matching candidate before enforcing `NOT NULL`. Do not import `database/online_voting.sql` into an existing database because it drops and recreates tables.
3. Ensure Java 21 and MySQL 8 are installed, and verify the database credentials.
4. From the folder containing `pom.xml`, run `./mvnw.cmd clean verify` in PowerShell.
5. Run the app with `./run-local.ps1`. Use an admin password of at least 12 characters. If an admin already exists, the configured password does not reset it; log in with the existing account.
6. Follow `docs/TEST_PLAN.md` and confirm every expected database row in your local MySQL instance.

## Minimum acceptance checks

- Invalid admin and voter credentials are rejected; valid credentials work.
- Voter signup stores a BCrypt password hash and only accepts eligible master-list voter IDs.
- A closed election rejects votes; an open election accepts a valid vote.
- A voter cannot vote twice, including simultaneous duplicate requests.
- Each vote stores the voter ID, candidate ID, and election type.
- Opening/closing the election updates both `status` and `open`.
- Candidate create/update/delete works only for admins.
- Results match stored votes; winner announcement is blocked while election is open and stores an announcement timestamp.
- Contact messages persist.

A successful Maven build is not the same as passing these acceptance checks. Do not use real voter data or deploy this demo for a real election without an independent security, privacy, accessibility, and legal review.


## Follow-up privacy and voter-profile update

The voter homepage now displays profile details returned from the authenticated `/api/session` endpoint. The vote-status API and voter-facing status page expose participation only, not the selected candidate. However, the legacy `votes` table still stores voter ID and candidate ID together. This update does not achieve database-level ballot secrecy; use only for demos until a separately audited anonymous-ballot architecture is designed and implemented. The current application also has one global election status, not independently scheduled elections.
