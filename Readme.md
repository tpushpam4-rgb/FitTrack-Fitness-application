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

The defaults are configured for a local MySQL instance with username `root` and password `root`. If your MySQL password is different, set environment variable `DB_PASSWORD` before running, or update the local `spring.datasource.password` value in `src/main/resources/application.properties` (do not commit real passwords to GitHub).

Optional environment variables:

- `DB_URL` — JDBC URL (default `jdbc:mysql://localhost:3306/fittrack_db?...`)
- `DB_USERNAME` — database username (default `root`)
- `DB_PASSWORD` — database password (default `root`, local development only)
- `JWT_SECRET_BASE64` — Base64-encoded secret for signing tokens; set your own strong secret before deployment
- `JWT_EXPIRATION_MS` — token lifetime in milliseconds (default 172800000)

### 4. Run the application

From the project root, use IntelliJ's Maven panel and run `spring-boot:run`, or in PowerShell run:

```powershell
.\mvnw.cmd spring-boot:run
```

The first run may need an internet connection to download Maven dependencies. If the Maven wrapper cannot start because `maven-wrapper.jar` is missing, install Maven and run `mvn spring-boot:run` instead.

Open `http://localhost:8080/` in your browser. Register a normal user and log in. The dashboard, activity tracker, community, recommendations, and **Weight & Nutrition** pages are served by the same application. To test the admin page, change one user's `role` to `ADMIN` directly in your local database after registering; do not expose public admin registration.

## Main API endpoints

| Method | Endpoint | Purpose | Authentication |
|---|---|---|---|
| POST | `/api/auth/register` | Register a normal user | Public |
| POST | `/api/auth/login` | Login and receive JWT | Public |
| GET | `/api/activities` | List your activities | JWT |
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
- The default database password and JWT secret are for local development only. Use strong environment-provided values before deployment.
- This is an educational project starter, not a security-audited production service.

## Database tables

Hibernate creates or updates tables for users, activities, recommendations, weight entries, and nutrition entries (`spring.jpa.hibernate.ddl-auto=update`). Back up data before changing entity models.

## Attribution and licence

This project is adapted from [Fitness-tracker by sudhanshu-chauhan18](https://github.com/sudhanshu-chauhan18/Fitness-tracker). Review and comply with the original repository's licence and attribution requirements before redistributing or submitting the adapted project. Make sure your submission accurately describes your own changes.

### Assigning an administrator locally

For a college demo, register your own account first. Then use MySQL Workbench to promote only that account:

```sql
UPDATE user SET role = 'ADMIN' WHERE email = 'your-email@example.com';
```

Replace the email with your registered email, log out, and log in again so a fresh JWT includes the updated role. If your local schema uses a different table name, inspect the tables created by Hibernate first. Never enable public administrator registration.
