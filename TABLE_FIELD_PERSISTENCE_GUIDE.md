# Database field persistence guide

## Important
An empty table is not automatically a bug. Each table is populated by a specific workflow. The read-only SQL audit is `database/audit_all_table_fields.sql`; run it in MySQL Workbench or DBeaver to inspect row counts, blank required fields, and account-table consistency. Back up the database before running any migration.

## Expected source of data by table

| Table | When rows should be present | Fields expected to be populated |
|---|---|---|
| `admin` | When the first admin is bootstrapped from environment configuration | `username`, BCrypt `password_hash`; `id` is generated |
| `candidates` | When seed data is imported or admin creates a candidate | `candidate_name`, `party_name`, `symbol`, `photo`, `election_type`; `id` generated |
| `contact_messages` | After a valid contact form submission | `name`, `email`, `subject`, `message`; `id` generated |
| `election_status` | On fresh schema setup; row `id=1` represents election state | `status` and `open` updated together when opened/closed |
| `users` | After successful voter signup; mirrored to `voter_account` | `full_name`, `email`, `age`, `voter_id`, BCrypt `password`; `id` generated |
| `voter_account` | After successful voter signup; authentication reads this table | `voter_id`, `email`, BCrypt `password_hash`; `id` generated |
| `voter_master` | When eligible-voter data is loaded by the administrator/database seed | `voter_id`, official `full_name`, `age`, `eligible` |
| `votes` | Only after an eligible, authenticated voter votes while election is open | `voter_id`, `candidate_id`, `election_type`; `id` generated; unique voter constraint blocks duplicate votes |
| `winner` | Only after election is closed and an admin announces a winner | `candidate_id`, `announcement_date`; `id` generated |

## Registration behavior

Signup verifies the voter ID against `voter_master`, checks eligibility, validates the entered name and age against the official master record, and validates email/password. It writes the same BCrypt password hash to `voter_account.password_hash` and `users.password` in one transaction. The raw password is never saved. If either write fails, the transaction rolls back both writes.

The existing `voter_master` record is the source of truth for a voter's official name and age. Signup must not create an eligible-voter master record from arbitrary client-submitted information.

## Safe verification workflow

1. Back up the database.
2. Run `database/audit_all_table_fields.sql` (read-only).
3. Test one demo voter using an ID already present and eligible in `voter_master`; enter the matching official name and age.
4. Check `SELECT id, full_name, email, age, voter_id FROM users;` and `SELECT id, voter_id, email, LENGTH(password_hash) AS hash_length FROM voter_account;`. Do not display or share the password/hash values.
5. Submit a demo contact message, add/update a candidate as admin, open/close election, cast a test vote, and announce winner only after closing the election; rerun the audit after each workflow.
6. Empty `votes`, `contact_messages`, or `winner` before their corresponding workflow is normal. An empty `voter_master` means signup will reject every voter ID until the eligible voter list is loaded.

## Note about the `users` table

`users` and `voter_account` are distinct tables, intentionally mirrored for this project. They should have matching voter IDs/emails after signup. Avoid manually inserting a row into only one table because that can cause inconsistent login and registration checks.
