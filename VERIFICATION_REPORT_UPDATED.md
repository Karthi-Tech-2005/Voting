# Verification Report – Updated ZIP

| Check | Result | Evidence / limitation |
|---|---|---|
| ZIP archive integrity | PASS | `unzip -t` reported no archive errors before modifications. The final archive is rechecked after packaging. |
| Java runtime | PASS | OpenJDK 21.0.12 is available in the build environment. |
| Source inventory | PASS | Inspected the Java source inventory (56 Java files including test) and 13 HTML pages in the source archive. |
| Session profile implementation | STATIC REVIEW | Controller now derives voter identity from Spring Security principal and loads profile details from repositories. Runtime DB integration not executed. |
| Voter homepage profile rendering | STATIC REVIEW | Uses server session response and `textContent`; browser execution not performed. |
| Candidate-choice API disclosure | STATIC REVIEW | Vote status endpoints now return a DTO without candidate ID. Database schema still correlates voter and candidate. |
| Database credential default | PASS (CONFIG REVIEW) | No hardcoded password fallback remains; `DB_PASSWORD` must be configured. |
| Error disclosure settings | PASS (CONFIG REVIEW) | Message, binding errors and stack traces disabled in default properties. |
| Java compilation | NOT RUN | Maven is not installed; Maven Wrapper attempted to download Maven 3.9.16 but network access to Maven Central failed. |
| JUnit / Spring context tests | NOT RUN | Requires Maven dependencies and a test execution environment. |
| MySQL migrations / Hibernate validation | NOT RUN | No MySQL service or user database credentials available in this environment. |
| Browser end-to-end tests | NOT RUN | No browser automation environment connected to the application/database. |
| Full security audit | NOT RUN | Static review is not a substitute for penetration testing and independent audit. |

## Build command to run locally

Windows PowerShell, from the folder containing `pom.xml`:

```powershell
$env:DB_PASSWORD = "your-local-mysql-password"
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```

Then test `http://localhost:8080/`, sign in with an approved voter, verify the actual name and profile status, check `/api/session`, cast a test vote, verify redirect to home, and confirm `view_vote.html` displays participation only. Use a disposable test database; never test by casting votes in a real election.
