Voter registration workflow
============================

New voters submit registration details without a pre-existing voter_master row.
The registration is saved in users and voter_account with approval_status=PENDING.
The administrator must independently verify the identity and eligibility evidence before approval.
On approval, the application creates the trusted voter_master record and marks the account APPROVED.
Pending and rejected accounts cannot log in. Voting remains restricted to authenticated approved voters.

Database prerequisite: ensure voter_account has approval_status and rejection_reason columns
by applying V5__voter_registration_approval.sql. Existing accounts retain APPROVED status.
