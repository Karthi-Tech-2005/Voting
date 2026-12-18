-- Non-destructive migration for the existing online_voting database.
-- Back up the database before applying this migration.
USE online_voting;

-- Existing registered accounts retain their previous access; only new registrations
-- created after this migration are explicitly saved as PENDING by SignupService.
ALTER TABLE voter_account
    ADD COLUMN approval_status VARCHAR(20) NOT NULL DEFAULT 'APPROVED',
    ADD COLUMN rejection_reason VARCHAR(1000) NULL;

ALTER TABLE voter_account
    ALTER COLUMN approval_status SET DEFAULT 'PENDING';

CREATE INDEX idx_voter_account_approval_status
    ON voter_account (approval_status);
