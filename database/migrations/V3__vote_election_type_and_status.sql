-- Safe, non-destructive migration for an EXISTING online_voting database.
-- Back up the database before running this file.
USE online_voting;

-- Populate legacy vote election types from their candidate before enforcing NOT NULL.
UPDATE votes v
JOIN candidates c ON c.id = v.candidate_id
SET v.election_type = c.election_type
WHERE v.election_type IS NULL OR TRIM(v.election_type) = '';

-- If this query returns any rows, investigate them before running the ALTER below.
SELECT id, candidate_id, voter_id
FROM votes
WHERE election_type IS NULL OR TRIM(election_type) = '';

ALTER TABLE votes MODIFY COLUMN election_type VARCHAR(255) NOT NULL;

-- Keep the text status consistent with the existing boolean flag.
UPDATE election_status
SET status = CASE WHEN open = b'1' THEN 'OPEN' ELSE 'CLOSED' END
WHERE status IS NULL OR TRIM(status) = '' OR status NOT IN ('OPEN', 'CLOSED');

ALTER TABLE election_status MODIFY COLUMN status VARCHAR(20) NOT NULL;
