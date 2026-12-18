# Online Voting System (college/demo project)

A Java Spring Boot + MySQL backend with HTML/CSS/JavaScript frontend. This is an educational demo, not a certified system for public elections.

## Requirements
- JDK 21
- MySQL 8.x
- VS Code (optional)
- Maven Wrapper included in this repository

## 1. Create the database

For a fresh local demo database, create it first:

```sql
CREATE DATABASE online_voting CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Then import `database/online_voting.sql` into that **fresh database**. The dump includes sample records and `DROP TABLE` statements; importing it into an existing database can delete data. For an existing database, back it up and review/run `database/migrations/V2__dashboard_auth_voter_tables.sql` instead. Check duplicate voter IDs before adding the unique vote constraint.

## 2. Configure and run locally (Windows / PowerShell)

The project intentionally does not hard-code a MySQL or admin password. The simplest local launch is the included interactive script. It prompts for the MySQL `root` password and an admin username/password without echoing the passwords on screen:

```powershell
Set-ExecutionPolicy -Scope Process Bypass
.\run-local.ps1
```

Run this from the extracted project folder. The script sets environment variables only for the current PowerShell process and starts Spring Boot. Keep the terminal open while using the app. If the admin account already exists, enter that existing admin password; the initializer does not overwrite an existing account. For a fresh database, choose a strong admin password of at least 12 characters.

Alternatively, set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `APP_ADMIN_USERNAME`, and `APP_ADMIN_PASSWORD` in the same terminal before running Maven. Do not commit real secrets or use demo credentials in production.

## 3. Build and run the backend

Open PowerShell in the folder containing `pom.xml`:

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```

If the Maven Wrapper cannot download Maven, install Maven locally and run `mvn clean verify` and `mvn spring-boot:run`. The application listens on port 8080. A failed database login usually means `DB_PASSWORD` does not match the local MySQL account password or the user lacks permissions; the Hibernate dialect message after it is usually a downstream symptom of the failed connection.

## 4. Open the application

The frontend is packaged in `src/main/resources/static/` and is served by Spring Boot. Start the backend as described above, then open `http://localhost:8080/`. Do not open the HTML files with `file://` or use a separate Live Server for the packaged application. The frontend sends the server session cookie and obtains CSRF tokens for unsafe API requests.

## 5. Dashboard definitions
- **Total Users**: registered login accounts in `voter_account`.
- **Total Voters**: eligible voters in `voter_master`.
- **Total Votes**: saved vote records.
- **Candidates**: candidate rows.
- **Yet To Vote**: eligible voters minus distinct eligible voters who voted.

The counts depend on the eligible voter list being correctly populated. Review the migration and test data before interpreting counts.

For a fresh demo database, `VOTER00001` through `VOTER00006` are eligible but not registered. Use one of these IDs to test signup, then log in with the email/password you registered. The accepted voter ID format is 4–20 alphanumeric characters.

## 6. Tests

```powershell
.\mvnw.cmd clean verify
```

The test profile uses an in-memory H2 database so basic context/repository tests do not depend on your local MySQL credentials. You should additionally test with a fresh MySQL database: signup, login, candidate CRUD, opening/closing an election, one-vote-only enforcement, results, winner announcement, session expiry, unauthorized API calls, and logout.

## Security notes
- The backend uses server-side Spring Security sessions, role-based endpoint rules, BCrypt password hashes, a restricted CORS allowlist, and CSRF tokens for unsafe requests.
- `localStorage` is used only for frontend display/navigation convenience; it is not the source of backend authorization.
- Keep secrets out of source control and logs.
- This remains a college/demo implementation. A real election system requires independent security review, privacy design, auditability, operational controls, and jurisdiction-specific certification.

## Documentation pack
See `docs/` for the project report (DOCX/PDF and editable Markdown source), presentation deck, SRS, architecture/ERD notes, installation/user manual, API inventory, test plan, and viva questions. Replace all placeholders and add screenshots from your own running application before academic submission. The test plan intentionally marks runtime checks as NOT RUN until you execute them on your machine.


## Vote submission flow

After the backend confirms a successful vote, the voting page displays a confirmation and automatically redirects the voter to `home.html`. The home page displays a temporary confirmation notice. The backend remains responsible for enforcing one vote per voter; the frontend redirect is not a substitute for that server-side check.

## Release validation note
This archive contains the project source and documentation, not generated Maven `target/` build output. The duplicate `Front_End/` copy has been removed; the canonical frontend is `src/main/resources/static/`. Run `.\mvnw.cmd clean verify` from the folder containing `pom.xml` on a machine with JDK 21 and Maven Central access before demonstrating the project. Backend build and live database/browser integration checks were not rerun while preparing this archive; follow `docs/TEST_PLAN.md` and `VERIFICATION_CHECKLIST.md`. This is a student/demo project, not a certified public-election platform.


## Voter registration approval

See [Voter Approval Workflow](docs/VOTER_APPROVAL_WORKFLOW.md) for the registration
validation, admin approval/rejection process, login enforcement, and V5 database
migration instructions.


## Updated voter profile and privacy behavior

The voter homepage now reads the signed-in identity from `GET /api/session`. The server resolves the voter's name, voter ID, approval state, eligibility and participation status from the database. The browser does not use `localStorage` as an authentication source. `view_vote.html` shows participation only and does not return or display the selected candidate.

### Required environment variables

Configure these before starting the application:

- `DB_URL` (default: `jdbc:mysql://localhost:3306/online_voting`)
- `DB_USERNAME` (default: `root`)
- `DB_PASSWORD` (required for your MySQL account; there is no hardcoded fallback)
- `APP_ADMIN_USERNAME` and `APP_ADMIN_PASSWORD` (initial admin bootstrap; password must be at least 12 characters)
- `SESSION_COOKIE_SECURE=true` when deployed behind HTTPS; leave false only for local HTTP development.

Example PowerShell (replace the values with your own local configuration):

```powershell
$env:DB_PASSWORD = "your-local-mysql-password"
$env:APP_ADMIN_USERNAME = "admin"
$env:APP_ADMIN_PASSWORD = "use-a-long-unique-password"
$env:SESSION_COOKIE_SECURE = "false"
.\mvnw.cmd spring-boot:run
```

### Important scope and security limitations

- The current data model represents one globally opened/closed election. It does not yet support independently scheduled multiple elections or election-specific countdowns.
- The existing `votes` table stores `voter_id` and `candidate_id` in the same row. The API and voter UI no longer disclose the selected candidate, but a database operator with direct table access can still correlate voter and candidate. This is **not cryptographic or database-level ballot secrecy**. A production-grade secret ballot requires a separately designed participation ledger and anonymous ballot store, plus audited migration and operational controls.
- This project is an educational/demo system. Do not use it to administer a legally binding public election without independent security, privacy, accessibility, operational and legal review.
#   V o t i n g  
 