# FitTrack — Fitness Tracking Application

FitTrack is a student-friendly full-stack fitness tracking project built with **Java 21, Spring Boot 3.5.x, Maven, HTML, CSS, JavaScript, Spring Security, JWT, and MySQL**. It is adapted from the upstream Fitness Tracker project; see the attribution section below and preserve the upstream licence.

## Features

- User registration and JWT-based login
- Fitness activity logging and history
- Activity-based recommendations
- Community page
- Weight history saved in MySQL
- Nutrition logging (calories, protein, carbohydrates, fat) saved in MySQL
- Weight and nutrition history page with totals for saved food entries
- Role-protected administrator dashboard and user-list API
- Responsive HTML/CSS/JavaScript frontend served by Spring Boot
- Swagger API documentation at `/swagger-ui.html`

## Technology stack

- Java 21
- Spring Boot 3.5.6
- Maven
- Spring Data JPA / Hibernate
- MySQL 8+
- Spring Security and JWT
- HTML5, CSS3 and vanilla JavaScript

## Run on Windows (IntelliJ IDEA)

### 1. Install prerequisites

Install Java 21, MySQL 8+, and IntelliJ IDEA. Open the extracted `Fitness-tracker-main` folder in IntelliJ as a Maven project.

### 2. Create the database

Run this in MySQL Workbench:

```sql
CREATE DATABASE fittrack_db;
```

### 3. Configure database credentials

Set `DB_USERNAME` and `DB_PASSWORD` as environment variables before running. The application does not provide a default database password.

Optional environment variables:

- `DB_URL` — JDBC URL (default `jdbc:mysql://localhost:3306/fittrack_db?...`)
- `DB_USERNAME` — database username (default `root`)
- `DB_PASSWORD` — database password (required)
- `JWT_SECRET_BASE64` — required Base64-encoded secret for signing tokens (must decode to at least 32 random bytes)
- `JWT_EXPIRATION_MS` — token lifetime in milliseconds (default 172800000)\n- `CORS_ALLOWED_ORIGINS` — comma-separated exact frontend origins (default `http://localhost:8080`)

Generate a strong JWT signing secret in PowerShell and set it for the current terminal:

```powershell
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET_BASE64 = [Convert]::ToBase64String($bytes)
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-mysql-password"
$env:CORS_ALLOWED_ORIGINS = "http://localhost:8080"
```

Do not commit these environment values or real secrets.

### 4. Run the application

From the project root, use IntelliJ's Maven panel and run `spring-boot:run`, or in PowerShell run:

```powershell
.\mvnw.cmd spring-boot:run
```

The first run may need an internet connection to download Maven dependencies. If the Maven wrapper cannot start because `maven-wrapper.jar` is missing, install Maven and run `mvn spring-boot:run` instead.

Open `http://localhost:8080/` in your browser. Register a normal user and log in. The dashboard, activity tracker, community, recommendations, and **Weight & Nutrition** pages are served by the same application. To test the admin page, change one user's `role` to `ADMIN` directly in your local database after registering; do not expose public admin registration.

## Tests

Run the unit and Spring integration tests with:

```powershell
.\\mvnw.cmd clean test
```

The test profile uses an in-memory H2 database and a test-only JWT secret. It does not use production credentials.

## Main API endpoints

| Method | Endpoint | Purpose | Authentication |
|---|---|---|---|
| POST | `/api/auth/register` | Register a normal user | Public |
| POST | `/api/auth/login` | Login and receive JWT | Public |
| GET | `/api/activities` | List your activities | JWT |\n| GET | `/api/activities/jdbc-count` | Count your activities using parameterized JDBC SQL | JWT |
| POST | `/api/activities` | Save an activity | JWT |
| GET | `/api/weight` | List your weight entries | JWT |
| POST | `/api/weight` | Save a weight entry | JWT |
| GET | `/api/nutrition` | List your food entries | JWT |
| POST | `/api/nutrition` | Save a food entry | JWT |
| GET | `/api/admin/users` | List users | ADMIN authority |
| GET | `/api/users/community` | List community display names | JWT |

For authenticated API requests, send `Authorization: Bearer <token>`.

## Important security notes

- Public registration always creates a `USER`; users cannot make themselves administrators through the registration form.
- Password hashes are not included in API user responses.
- Activity ownership is derived from the authenticated JWT rather than a client-supplied user ID.
- No default JWT secret is included. The app refuses to start if `JWT_SECRET_BASE64` is missing, invalid, or shorter than 256 bits.
- CORS allows only the exact origins configured in `CORS_ALLOWED_ORIGINS`; do not use `*` for a credentialed API.
- Recommendation inbox and activity endpoints verify that the requested records belong to the authenticated user. Community tips can target a recipient only when the selected activity belongs to that recipient.
- This is an educational project starter, not a security-audited production service.

## Database tables

Hibernate creates or updates tables for users, activities, recommendations, weight entries, and nutrition entries (`spring.jpa.hibernate.ddl-auto=update`). Back up data before changing entity models.

## Attribution and licence
## Attribution and Licence

FitTrack is a fitness tracking web application adapted from
an existing project and further developed for a GUVI project review.

Technologies used include Java, Spring Boot, MySQL,
HTML, CSS, and JavaScript.

Original project attribution is retained in accordance
with the original project's licence.

### Assigning an administrator locally

For a college demo, register your own account first. Then use MySQL Workbench to promote only that account:

```sql
UPDATE user SET role = 'ADMIN' WHERE email = 'your-email@example.com';
```

Replace the email with your registered email, log out, and log in again so a fresh JWT includes the updated role. If your local schema uses a different table name, inspect the tables created by Hibernate first. Never enable public administrator registration.
