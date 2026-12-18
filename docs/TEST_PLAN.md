# Test Plan and Acceptance Checklist

## Test environment record
- OS: ____________________
- Java version (`java -version`): ____________________
- MySQL version: ____________________
- Browser: ____________________
- Git/ZIP version or date: ____________________
- Tester/date: ____________________

## Automated verification
Run `./mvnw clean verify` on macOS/Linux or `.\mvnw.cmd clean verify` in Windows PowerShell. Save the complete terminal output. A successful package command alone does not prove every security or business rule has been tested.

## Manual functional/security test cases
| ID | Scenario | Expected result | Actual result | Status |
|---|---|---|---|---|
| TC-01 | Register with eligible unused voter ID | Account created | Fill after test | NOT RUN |
| TC-02 | Register with ineligible voter ID | Rejected safely | Fill after test | NOT RUN |
| TC-03 | Register same voter ID twice | Duplicate rejected | Fill after test | NOT RUN |
| TC-04 | Login with correct password | Session established | Fill after test | NOT RUN |
| TC-05 | Login with incorrect password | Generic rejection | Fill after test | NOT RUN |
| TC-06 | Access protected API unauthenticated | 401/403 or documented rejection | Fill after test | NOT RUN |
| TC-07 | Voter accesses admin-only endpoint | Forbidden/rejected | Fill after test | NOT RUN |
| TC-08 | Cast vote while election closed | Rejected; no vote stored | Fill after test | NOT RUN |
| TC-09 | Cast vote while open | One vote persisted | Fill after test | NOT RUN |
| TC-10 | Same voter attempts second vote | Rejected; count unchanged | Fill after test | NOT RUN |
| TC-11 | Two concurrent vote requests | At most one accepted | Fill after test | NOT RUN |
| TC-12 | Candidate does not exist | Rejected; no vote stored | Fill after test | NOT RUN |
| TC-13 | Invalid/missing input | Validation error, no server crash | Fill after test | NOT RUN |
| TC-14 | Logout then call protected API | Session invalidated/rejected | Fill after test | NOT RUN |
| TC-15 | Result tally compared with vote rows | Counts match | Fill after test | NOT RUN |
| TC-16 | Fresh SQL import and startup | Application connects successfully | Fill after test | NOT RUN |
| TC-17 | Browser frontend/API integration | No blocking console/network errors | Fill after test | NOT RUN |

## Release gate
Do not claim all tests passed unless the tester records evidence. Attach terminal output, screenshots, and relevant database checks to the final report. Any failed test should have a bug ID, root cause, fix, and retest result.
