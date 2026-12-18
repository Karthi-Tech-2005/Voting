# Verification checklist

Run `mvnw.cmd clean verify` and record the result before presenting the project.

## Automated checks
- [ ] Maven `clean verify` succeeds from a clean checkout.
- [ ] Test profile context loads with H2.
- [ ] Dashboard eligible/pending-voter calculation test passes.
- [ ] Vote uniqueness is enforced by the database.

## Manual MySQL integration checks
- [ ] Fresh schema imports without errors.
- [ ] Existing-database migration is backed up and reviewed before use.
- [ ] Dashboard counts match direct SQL queries.
- [ ] Invalid login returns 401; no password/hash is logged.
- [ ] Voter can access only voter endpoints after login.
- [ ] Admin can access dashboard and management endpoints after login.
- [ ] Unauthenticated requests to protected endpoints return 401/403.
- [ ] Missing/invalid CSRF token is rejected for state-changing requests.
- [ ] Ineligible voter cannot cast a vote.
- [ ] Closed election rejects votes.
- [ ] Duplicate and concurrent vote attempts result in at most one saved vote.
- [ ] Invalid candidate ID is rejected.
- [ ] Winner cannot be announced while election is open or for a nonexistent candidate.
- [ ] Logout invalidates the server session.

Do not describe the project as fully verified until the automated and manual checks have been run and recorded.
