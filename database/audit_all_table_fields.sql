-- Read-only audit for the existing online_voting database.
-- This script never inserts, updates, or deletes data.
USE online_voting;

-- 1) Row counts: an empty table can be normal until its feature is used.
SELECT 'admin' AS table_name, COUNT(*) AS row_count FROM admin
UNION ALL SELECT 'candidates', COUNT(*) FROM candidates
UNION ALL SELECT 'contact_messages', COUNT(*) FROM contact_messages
UNION ALL SELECT 'election_status', COUNT(*) FROM election_status
UNION ALL SELECT 'users', COUNT(*) FROM users
UNION ALL SELECT 'voter_account', COUNT(*) FROM voter_account
UNION ALL SELECT 'voter_master', COUNT(*) FROM voter_master
UNION ALL SELECT 'votes', COUNT(*) FROM votes
UNION ALL SELECT 'winner', COUNT(*) FROM winner;

-- 2) Missing/blank required values on rows that already exist.
-- A result of 0 means no existing row is missing that required value.
SELECT 'admin.username' AS field_name, COUNT(*) AS missing_rows FROM admin WHERE username IS NULL OR TRIM(username) = ''
UNION ALL SELECT 'admin.password_hash', COUNT(*) FROM admin WHERE password_hash IS NULL OR TRIM(password_hash) = ''
UNION ALL SELECT 'candidates.candidate_name', COUNT(*) FROM candidates WHERE candidate_name IS NULL OR TRIM(candidate_name) = ''
UNION ALL SELECT 'candidates.party_name', COUNT(*) FROM candidates WHERE party_name IS NULL OR TRIM(party_name) = ''
UNION ALL SELECT 'candidates.symbol', COUNT(*) FROM candidates WHERE symbol IS NULL OR TRIM(symbol) = ''
UNION ALL SELECT 'candidates.photo', COUNT(*) FROM candidates WHERE photo IS NULL OR TRIM(photo) = ''
UNION ALL SELECT 'candidates.election_type', COUNT(*) FROM candidates WHERE election_type IS NULL OR TRIM(election_type) = ''
UNION ALL SELECT 'contact_messages.name', COUNT(*) FROM contact_messages WHERE name IS NULL OR TRIM(name) = ''
UNION ALL SELECT 'contact_messages.email', COUNT(*) FROM contact_messages WHERE email IS NULL OR TRIM(email) = ''
UNION ALL SELECT 'contact_messages.subject', COUNT(*) FROM contact_messages WHERE subject IS NULL OR TRIM(subject) = ''
UNION ALL SELECT 'contact_messages.message', COUNT(*) FROM contact_messages WHERE message IS NULL OR TRIM(message) = ''
UNION ALL SELECT 'election_status.status', COUNT(*) FROM election_status WHERE status IS NULL OR TRIM(status) = ''
UNION ALL SELECT 'users.full_name', COUNT(*) FROM users WHERE full_name IS NULL OR TRIM(full_name) = ''
UNION ALL SELECT 'users.email', COUNT(*) FROM users WHERE email IS NULL OR TRIM(email) = ''
UNION ALL SELECT 'users.voter_id', COUNT(*) FROM users WHERE voter_id IS NULL OR TRIM(voter_id) = ''
UNION ALL SELECT 'users.password', COUNT(*) FROM users WHERE password IS NULL OR TRIM(password) = ''
UNION ALL SELECT 'users.age', COUNT(*) FROM users WHERE age IS NULL OR age < 18
UNION ALL SELECT 'voter_account.voter_id', COUNT(*) FROM voter_account WHERE voter_id IS NULL OR TRIM(voter_id) = ''
UNION ALL SELECT 'voter_account.email', COUNT(*) FROM voter_account WHERE email IS NULL OR TRIM(email) = ''
UNION ALL SELECT 'voter_account.password_hash', COUNT(*) FROM voter_account WHERE password_hash IS NULL OR TRIM(password_hash) = ''
UNION ALL SELECT 'voter_master.voter_id', COUNT(*) FROM voter_master WHERE voter_id IS NULL OR TRIM(voter_id) = ''
UNION ALL SELECT 'voter_master.full_name', COUNT(*) FROM voter_master WHERE full_name IS NULL OR TRIM(full_name) = ''
UNION ALL SELECT 'voter_master.age', COUNT(*) FROM voter_master WHERE age IS NULL OR age < 0
UNION ALL SELECT 'votes.voter_id', COUNT(*) FROM votes WHERE voter_id IS NULL OR TRIM(voter_id) = ''
UNION ALL SELECT 'votes.candidate_id', COUNT(*) FROM votes WHERE candidate_id IS NULL
UNION ALL SELECT 'votes.election_type', COUNT(*) FROM votes WHERE election_type IS NULL OR TRIM(election_type) = ''
UNION ALL SELECT 'winner.candidate_id', COUNT(*) FROM winner WHERE candidate_id IS NULL
UNION ALL SELECT 'winner.announcement_date', COUNT(*) FROM winner WHERE announcement_date IS NULL;

-- 3) Cross-table consistency checks.
-- Any returned row indicates an account without a corresponding users row.
SELECT va.voter_id, 'missing users mirror' AS issue
FROM voter_account va
LEFT JOIN users u ON UPPER(TRIM(u.voter_id)) = UPPER(TRIM(va.voter_id))
WHERE u.id IS NULL;

-- Any returned row indicates a users row without a corresponding voter_account row.
SELECT u.voter_id, 'missing voter_account mirror' AS issue
FROM users u
LEFT JOIN voter_account va ON UPPER(TRIM(va.voter_id)) = UPPER(TRIM(u.voter_id))
WHERE va.id IS NULL;

-- Detect mirrored account rows whose fields drifted (does not print password hashes).
SELECT u.voter_id, 'email mismatch between users and voter_account' AS issue
FROM users u JOIN voter_account va
  ON UPPER(TRIM(va.voter_id)) = UPPER(TRIM(u.voter_id))
WHERE LOWER(TRIM(u.email)) <> LOWER(TRIM(va.email));

SELECT u.voter_id, 'password hash mismatch between users and voter_account' AS issue
FROM users u JOIN voter_account va
  ON UPPER(TRIM(va.voter_id)) = UPPER(TRIM(u.voter_id))
WHERE u.password <> va.password_hash;

-- Votes should record the election type of the selected candidate.
SELECT v.id, v.voter_id, 'vote election_type differs from candidate election_type' AS issue
FROM votes v JOIN candidates c ON c.id = v.candidate_id
WHERE TRIM(v.election_type) <> TRIM(c.election_type);

-- Text and boolean election status should agree.
SELECT id, 'status/open mismatch' AS issue
FROM election_status
WHERE (open = b'1' AND status <> 'OPEN') OR (open = b'0' AND status <> 'CLOSED');

-- Winner rows should reference an existing candidate.
SELECT w.id, 'winner references missing candidate' AS issue
FROM winner w LEFT JOIN candidates c ON c.id = w.candidate_id
WHERE c.id IS NULL;

-- Election status should normally have one row with id=1.
SELECT 'expected exactly one election_status row with id=1' AS check_name
WHERE (SELECT COUNT(*) FROM election_status WHERE id = 1) <> 1;
