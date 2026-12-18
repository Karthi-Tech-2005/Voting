-- Safe, non-destructive migration: mirror existing registered voter accounts
-- into the legacy `users` table. Run against the existing online_voting DB.
-- Back up the database first. INSERT IGNORE skips rows that conflict with an
-- existing unique email or voter_id; it does not drop or overwrite records.
USE online_voting;

INSERT IGNORE INTO users (age, email, full_name, password, voter_id)
SELECT vm.age, va.email, vm.full_name, va.password_hash, UPPER(TRIM(va.voter_id))
FROM voter_account va
JOIN voter_master vm ON UPPER(TRIM(vm.voter_id)) = UPPER(TRIM(va.voter_id));
