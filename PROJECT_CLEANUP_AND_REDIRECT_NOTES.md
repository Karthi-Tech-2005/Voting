# Project cleanup and vote redirect changes

- Kept the Spring Boot source, database scripts/migrations, tests, Maven wrapper, and project documentation.
- Kept the canonical frontend in `src/main/resources/static/`, which Spring Boot serves directly.
- Removed the byte-for-byte duplicate `Front_End/` folder.
- Removed generated Maven `target/` output; it is recreated by `mvnw.cmd clean verify`.
- Removed unrelated `.github/modernize/` telemetry and hook files.
- Removed the unused `vote_success.html` intermediate page.
- After a successful server-confirmed vote, `vote_page.html` shows a confirmation and automatically redirects to `home.html`; the home page displays a temporary confirmation banner.
- One-vote enforcement remains on the backend in `VoteService` and the database uniqueness constraint.

This is an educational/demo application, not a certified public-election platform. Run the documented build and test plan with your own MySQL database before use.
