# FitTrack – Review 2 remediation notes

This update addresses the five review comments against the uploaded project.

## 1. Direct JDBC
- Added `ActivityJdbcDao`, which runs a parameterized SQL query through Spring's `JdbcTemplate` and the MySQL JDBC driver.
- Added authenticated endpoint `GET /api/activities/jdbc-count`.
- The user ID comes from the authenticated JWT principal, not from a query parameter or request body.

This is a focused direct-SQL implementation. If the evaluator expects full JDBC CRUD (insert, select, update, delete) rather than a JDBC query demonstration, extend the DAO with those operations as a separate follow-up.

## 2. CORS
- Removed wildcard origins.
- CORS now uses exact origins from `CORS_ALLOWED_ORIGINS`.
- Spring Security is configured to process CORS.
- The application rejects an empty origin list or `*`.

## 3. JWT secret
- Removed the default JWT secret.
- `JWT_SECRET_BASE64` is now mandatory.
- Startup validation rejects invalid Base64, secrets shorter than 32 decoded bytes, and non-positive token lifetimes.

## 4. Recommendation ownership
- A user can read only their own recommendation inbox.
- A user can read activity recommendations only for activities they own.
- A recommendation can be attached to a recipient's activity only if that activity belongs to the specified recipient.
- The sender identity is taken from the authenticated principal.

## 5. Automated tests
- Added JWT utility unit tests.
- Added recommendation ownership unit tests.
- Added JDBC DAO unit tests.
- Added Spring Boot integration tests for application startup, protected endpoints, CORS, and JDBC access using an in-memory H2 test database.

## Local verification

Set the environment variables described in `Readme.md`, then run:

```powershell
.\mvnw.cmd clean test
```

The uploaded project did not include `maven-wrapper.jar`, and Maven was not installed in the execution environment used to prepare this update. Therefore the test suite has **not yet been executed here**. Run the command locally and fix any environment-specific test failures before submitting. The production database remains MySQL; H2 is test-only.
