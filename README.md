# Online Voting System

A college/demo online voting application built with Java Spring Boot, MySQL, and an HTML/CSS/JavaScript frontend. It supports voter registration and approval, election administration, vote submission, and results.

> **Educational project:** This is not a certified system for public elections. Review the security limitations below before using it beyond a demo.

## Features

- Voter signup, login, and registration approval workflow
- Admin dashboard for managing voters, candidates, and election status
- Vote submission with server-side one-vote enforcement
- Results and winner display
- Spring Security sessions, role-based access, and CSRF protection
- Responsive frontend served by the Spring Boot application

## Built With

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- MySQL 8
- HTML, CSS, and JavaScript
- Maven Wrapper

## Requirements

- JDK 21
- MySQL 8
- Windows PowerShell for the included `run-local.ps1` script

## Run Locally

### 1. Create a fresh database

In MySQL, create the database:

```sql
CREATE DATABASE online_voting
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

Import `database/online_voting.sql` into that fresh database.

**Caution:** The SQL dump contains `DROP TABLE` statements and sample records. Importing it into an existing database can delete data. Back up existing data and review the migration files before applying changes to an existing database.

### 2. Configure and start the application

From the project folder in PowerShell, run:

```powershell
Set-ExecutionPolicy -Scope Process Bypass
.\run-local.ps1
```

The script prompts for your local MySQL password and an admin username and password. Keep the terminal open while using the application.

For a fresh database, use a strong admin password of at least 12 characters.

### 3. Open the application

Visit:

```text
http://localhost:8080/
```

The frontend is served by Spring Boot. Do not open its HTML files directly using `file://` or a separate Live Server.

## Alternative: Run with Maven

Set your environment variables in the same PowerShell terminal:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/online_voting"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-mysql-password"
$env:APP_ADMIN_USERNAME = "admin"
$env:APP_ADMIN_PASSWORD = "use-a-strong-password-at-least-12-characters"
$env:SESSION_COOKIE_SECURE = "false"
```

Then build and run:

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```

The Maven Wrapper may need internet access the first time it downloads Maven. If it cannot download Maven, install Maven locally and use:

```powershell
mvn clean verify
mvn spring-boot:run
```

## Configuration

| Variable | Purpose |
|---|---|
| `DB_URL` | MySQL JDBC URL; defaults to `jdbc:mysql://localhost:3306/online_voting` |
| `DB_USERNAME` | MySQL username; defaults to `root` |
| `DB_PASSWORD` | Password for the MySQL account |
| `APP_ADMIN_USERNAME` | Username for initial admin setup |
| `APP_ADMIN_PASSWORD` | Initial admin password; use at least 12 characters |
| `SESSION_COOKIE_SECURE` | Set to `true` when deployed behind HTTPS; use `false` only for local HTTP development |

Never commit real passwords, tokens, or other secrets to the repository.

## Tests

Run the project checks with:

```powershell
.\mvnw.cmd clean verify
```

The test profile uses an in-memory H2 database for basic tests. Also verify the application locally with MySQL, including voter signup and approval, login, election management, vote submission, results, session expiry, and logout.

## Project Documentation

See the `docs/` folder for the installation manual, API reference, architecture and ERD notes, software requirements, test plan, project report, presentation, and voter approval workflow.

## Current Scope and Security Limitations

- The application currently represents one globally opened or closed election; it does not support independently scheduled multiple elections.
- The database stores `voter_id` and `candidate_id` together in each vote record. The voter-facing interface does not display the selected candidate, but a database operator with direct access can correlate a voter with their selection. This is not cryptographic or database-level ballot secrecy.
- This project is for educational and demonstration purposes. A real election requires independent security and privacy review, ballot secrecy design, auditability, operational controls, accessibility review, and any required jurisdiction-specific certification.

## License

See the `LICENSE` file for license details.
