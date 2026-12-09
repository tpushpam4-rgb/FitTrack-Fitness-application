# FitTrack adaptation notes

Changes made to the supplied Fitness Tracker source:

- Changed Maven parent from Spring Boot 4.0.2 to Spring Boot 3.5.6 and updated Springdoc to the Spring Boot 3-compatible 2.8.13 line.
- Replaced Boot 4-specific web/test starter names with Spring Boot 3 starters.
- Renamed project branding to FitTrack.
- Added database-backed weight logging and nutrition logging endpoints plus a responsive Weight & Nutrition page.
- Added an administrator page and restricted user listing to an ADMIN authority.
- Prevented public registration from granting ADMIN role.
- Removed password hashes from user API responses.
- Made activity logging and personal activity listing derive the current user from the JWT instead of trusting a client-provided user ID.
- Added a community display-name API and community activity route so the community page doesn't need to display other users' email addresses.
- Moved database/JWT settings to environment-overridable properties and removed the original hard-coded Docker database password.
- Updated setup documentation and attribution.

Validation performed in the editing environment:

- `pom.xml` parsed as valid XML.
- Shared and embedded JavaScript passed Node syntax checks.
- A full Maven build could not be run because this environment could not download Maven/dependencies. Open the project in IntelliJ or run `mvnw.cmd clean test` on a machine with internet access to complete build verification.
