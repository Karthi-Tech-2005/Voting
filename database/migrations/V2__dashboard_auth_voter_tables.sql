-- Non-destructive migration for an existing online_voting database.
-- Back up the database before running this migration.
CREATE TABLE IF NOT EXISTS admin (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(100) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  PRIMARY KEY (id), UNIQUE KEY uk_admin_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS voter_master (
  voter_id VARCHAR(100) NOT NULL,
  full_name VARCHAR(255) NOT NULL,
  age INT NOT NULL,
  eligible BIT(1) NOT NULL DEFAULT b'0',
  PRIMARY KEY (voter_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS voter_account (
  id BIGINT NOT NULL AUTO_INCREMENT,
  voter_id VARCHAR(100) NOT NULL,
  email VARCHAR(255) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_voter_account_voter_id (voter_id),
  UNIQUE KEY uk_voter_account_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- These migrations preserve legacy account hashes. Verify legacy data before applying.
INSERT IGNORE INTO voter_master (voter_id, full_name, age, eligible)
SELECT UPPER(TRIM(voter_id)), full_name, age, (age >= 18) FROM users;
INSERT IGNORE INTO voter_account (voter_id, email, password_hash)
SELECT UPPER(TRIM(voter_id)), LOWER(TRIM(email)), password FROM users;

-- Extra eligible demo voters, intentionally not registered, for testing the signup workflow.
INSERT IGNORE INTO voter_master (voter_id, full_name, age, eligible) VALUES
('VOTER00001', 'Demo Voter One', 24, b'1'),
('VOTER00002', 'Demo Voter Two', 27, b'1'),
('VOTER00003', 'Demo Voter Three', 22, b'1'),
('VOTER00004', 'Demo Voter Four', 24, b'1'),
('VOTER00005', 'Demo Voter Five', 27, b'1'),
('VOTER00006', 'Demo Voter Six', 22, b'1');

-- Stop and investigate before adding the unique constraint if duplicate voter IDs exist.
-- Run: SELECT UPPER(TRIM(voter_id)), COUNT(*) FROM votes GROUP BY UPPER(TRIM(voter_id)) HAVING COUNT(*) > 1;
ALTER TABLE votes MODIFY candidate_id BIGINT NOT NULL, MODIFY voter_id VARCHAR(255) NOT NULL;
ALTER TABLE votes ADD UNIQUE KEY uk_votes_voter_id (voter_id);
ALTER TABLE votes ADD CONSTRAINT fk_votes_candidate FOREIGN KEY (candidate_id) REFERENCES candidates (id) ON DELETE RESTRICT;
