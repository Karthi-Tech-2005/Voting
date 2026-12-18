# Fixed project notes

This package contains source-level fixes for two database persistence gaps:

1. `Vote.electionType` is now mapped to `votes.election_type` and set from the selected candidate when a vote is cast.
2. `ElectionStatus.status` is now mapped to `election_status.status` and saved as `OPEN` or `CLOSED` together with the boolean `open` field.
3. The fresh-install SQL schema matches these entity mappings.
4. `application.properties` no longer supplies default database/admin passwords. Use `run-local.ps1` to enter them securely.
5. The stale Maven `target/` build output has been omitted. Rebuild the project on your machine with the Maven Wrapper.

## Existing database

1. Back up `online_voting` first.
2. Run `database/migrations/V3__vote_election_type_and_status.sql` against the existing database. Review the SELECT result before proceeding with the ALTER statements. If any rows remain without an election type, correct them before enforcing NOT NULL.
3. Do **not** import `database/online_voting.sql` into an existing database: that file contains `DROP TABLE` statements and is for a fresh demo database only.

## Build and run (Windows PowerShell)

From the folder containing `pom.xml`:

```powershell
Set-ExecutionPolicy -Scope Process Bypass
.\run-local.ps1
```

The launcher prompts for the MySQL root password and an admin password of at least 12 characters. If the admin already exists, use that account's current password; bootstrap does not reset existing accounts. Keep the terminal open while testing.

For a build-only check, run:

```powershell
.\mvnw.cmd clean verify
```

## Suggested persistence checks

After running one test vote and opening/closing the election, inspect:

```sql
SELECT id, voter_id, candidate_id, election_type FROM votes;
SELECT id, status, open FROM election_status;
```

A successful build does not by itself prove every live workflow; run the full manual workflow described in `docs/TEST_PLAN.md` against your local MySQL instance. This is an educational demo, not a certified public-election system.
