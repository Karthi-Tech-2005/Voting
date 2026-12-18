# Registered voter data in both tables

New successful registrations now write to both `voter_account` and `users` in one Spring transaction. Both tables store the BCrypt password hash, never the raw password. The canonical name and age are copied from `voter_master`.

## Existing database

1. Back up `online_voting` first.
2. Run `database/migrations/V4__backfill_users_from_voter_accounts.sql` in MySQL Workbench/DBeaver. It uses `INSERT IGNORE` and does not drop tables.
3. Restart the Spring Boot application and register a new demo voter.
4. Verify using counts only:

```sql
USE online_voting;
SELECT COUNT(*) AS registered_accounts FROM voter_account;
SELECT COUNT(*) AS user_records FROM users;
```

For a newly registered voter, the counts should both increase by one. Existing conflicting rows are not overwritten by the migration. Check duplicates before resolving any skipped rows.

## Important

The active login service continues to authenticate against `voter_account`. `users` is mirrored for compatibility/reporting. Do not store plain-text passwords in either table. Do not run the fresh-install `database/online_voting.sql` on an existing database because it contains DROP TABLE statements.
