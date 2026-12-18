# User and Installation Manual

## Prerequisites
- Windows 10/11
- JDK 21
- MySQL 8.x and a working local database account
- VS Code and Live Server extension
- Internet access on first Maven Wrapper run (to download Maven/dependencies)

## Fresh installation
1. Extract the project ZIP to a writable folder.
2. Open MySQL Workbench or a MySQL terminal.
3. Create a fresh database: `CREATE DATABASE online_voting CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`
4. Import `database/online_voting.sql` into that fresh database.
5. **Warning:** the dump contains `DROP TABLE` statements. Never import it over a database with data you need. Back up first.
6. Open the `onlinevoting` folder in VS Code (the folder containing `pom.xml`).
7. Open PowerShell in that folder and run:

```powershell
Set-ExecutionPolicy -Scope Process Bypass
.\run-local.ps1
```

8. Enter your actual local MySQL password when prompted. Do not paste it into source files or commit it. Set a strong admin password of at least 12 characters when creating the first admin account.
9. Keep the backend terminal open. Start VS Code Live Server for `Front_End/index.html` using `http://localhost:5500` or `http://localhost:5501`.
10. Use the frontend to register with one of the eligible sample voter IDs listed in the README/SQL seed, log in, and exercise the supported workflow.

## Build/test commands
From the folder containing `pom.xml`:

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```

If the wrapper cannot download Maven, resolve network/proxy access or install Maven and use `mvn clean verify` / `mvn spring-boot:run`.

## Troubleshooting
- **Access denied for root:** the password is missing/wrong, or the MySQL account permissions are incorrect. Confirm the account can log in using the same password. The Hibernate dialect error is often a downstream symptom of the failed connection.
- **Port 8080 busy:** stop the other process or configure another port and update frontend API URLs if needed.
- **CORS error:** serve the frontend using one of the explicitly allowed local origins; do not use `file://`.
- **Admin login fails:** on a fresh DB, verify the startup script's admin username/password; if an admin row already exists, the initializer may not overwrite it. Reset only through a deliberate, documented admin recovery procedure.
- **SQL import warning:** use a fresh database for the provided dump; back up any existing data.

## Voter walkthrough
1. Open the frontend landing page.
2. Register with a valid eligible voter ID and the required details.
3. Log in using the credentials just registered.
4. Review election status and candidate information.
5. If the election is open, cast a vote and verify the success response.
6. Try to vote again; the server should reject a duplicate attempt.
7. Log out and verify protected pages/API requests require authentication.

## Administrator walkthrough
1. Open the admin login page.
2. Log in using the admin credentials configured for this environment.
3. Review dashboard counts and available candidate/election management controls.
4. Test election close/open behavior and result/winner views.
5. Verify an ordinary voter session cannot access admin-only endpoints.

This guide describes the intended demo workflow. Mark a step complete only after testing it against the running build.
