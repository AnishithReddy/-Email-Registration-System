# Email Registration & Authentication System

A full-stack email registration and authentication application built with **Angular**, **Spring Boot**, and **MySQL**. Users register with an email address, verify ownership through a one-time email link, create a password, log in, and securely reset their password when needed.

## Features

- Email-based registration with a verification link.
- Password creation only after email verification.
- Email/password login.
- Forgot-password flow with a one-time reset link.
- Reuses the password-creation page for registration and password reset.
- Password hashing with BCrypt.
- Secure random, single-use verification and reset tokens; only SHA-256 token hashes are stored.
- 15-minute expiry for registration and password-reset links.
- Password validation: 8–72 characters, including uppercase, lowercase, a number, and a special character.
- Request validation and centralized API exception handling.
- Rate limiting for login, registration, password-reset requests, and password-reset submissions.
- Responsive Angular interface.

> **Authentication scope:** This project currently uses email/password login and does not implement JWT or another persistent token-based login session.

## Technology stack

| Layer | Technologies |
|---|---|
| Frontend | Angular 20.3, TypeScript, HTML, CSS |
| Backend | Java 17, Spring Boot 4.0.8, Spring MVC |
| Persistence | Spring Data JPA, Hibernate, MySQL |
| Security utilities | Spring Security Crypto (BCrypt), `SecureRandom`, SHA-256 |
| Email | Spring Boot Mail, Gmail SMTP |
| Frontend tests | Jasmine, Karma |
| Backend build/tests | Maven, Spring Boot Test |

## Application structure

```text
Registration/
├── README.md
├── email-registration-backend/
│   ├── src/
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
└── email-registration-frontend/
    ├── src/
    ├── angular.json
    ├── package.json
    └── package-lock.json
```

### Backend package organization

```text
com.example.registration
├── config/
├── controller/
├── dto/
├── entity/
├── exception/
├── filter/
├── repository/
└── service/
```

### Frontend pages

| Route | Purpose |
|---|---|
| `/login` | Sign in with email and password |
| `/register` | Submit an email address to begin registration |
| `/password-creation?mode=register&token=...` | Create the initial password using the emailed registration link |
| `/forgot-password` | Request a password-reset email |
| `/password-creation?mode=reset&token=...` | Set a new password using the reset link |
| `/login-successful` | Login success page |

The root route redirects to `/login`.

## How it works

### Registration

1. The user submits an email address from the Angular registration page.
2. The backend normalizes the email and creates a pending user record.
3. The backend generates a cryptographically random token and emails a link to the user.
4. The raw token is included in the link; its SHA-256 hash is stored in the database.
5. The user opens the link and creates a password.
6. The backend validates the token and its expiry, hashes the password with BCrypt, marks the email as verified, and invalidates the registration token.

### Login

1. The user submits an email address and password.
2. The backend finds the normalized email and checks that the account is verified.
3. BCrypt verifies the submitted password against the stored password hash.
4. The API returns a login result.

### Password reset

1. The user submits an email address on the Forgot Password page.
2. The backend returns a generic response and, for an eligible verified account, emails a reset link.
3. The user opens the link and enters a new password on the shared password-creation page.
4. The backend validates the reset token, updates the BCrypt password hash, and invalidates the reset token.

## Database

Create the MySQL database before starting the backend:

```sql
CREATE DATABASE registration_db;
```

The application uses a `users` table managed by JPA/Hibernate (`spring.jpa.hibernate.ddl-auto=update`).

The user record includes:
- Email address and password hash.
- Email verification status.
- Registration token hash and expiry.
- Password-reset token hash and expiry.
- Account creation timestamp.

Raw verification/reset tokens and plaintext passwords are not stored in the database.

## API reference

Base URL: `http://localhost:8081`

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/users/register` | Start registration and send a verification email |
| `GET` | `/api/users/exists?email={email}` | Check whether an email exists |
| `POST` | `/api/users/password-creation` | Complete registration using a token and password |
| `POST` | `/api/auth/login` | Authenticate using email and password |
| `POST` | `/api/users/forgot-password` | Request a password-reset email |
| `POST` | `/api/users/reset-password` | Reset the password using a token |

### Request examples

**Register**

```json
{
  "email": "user@example.com"
}
```

**Login**

```json
{
  "email": "user@example.com",
  "password": "YourPassword1!"
}
```

**Complete registration**

```json
{
  "token": "TOKEN_FROM_EMAIL_LINK",
  "password": "YourPassword1!"
}
```

**Forgot password**

```json
{
  "email": "user@example.com"
}
```

**Reset password**

```json
{
  "token": "TOKEN_FROM_RESET_EMAIL",
  "password": "YourNewPassword1!"
}
```

Responses use JSON objects with fields such as `success`, `message`, and, where applicable, `email`. HTTP status codes communicate success and failure.

### Rate limits

The backend currently applies in-memory per-IP limits to these POST endpoints:

| Endpoint | Limit |
|---|---:|
| `/api/auth/login` | 5 requests per 60 seconds |
| `/api/users/register` | 5 requests per 10 minutes |
| `/api/users/forgot-password` | 5 requests per 15 minutes |
| `/api/users/reset-password` | 5 requests per 60 seconds |

When a limit is exceeded, the API returns HTTP `429 Too Many Requests` with a `Retry-After` header. These counters are held in application memory; they reset when the backend restarts and are not shared across multiple backend instances.

## Prerequisites

Install the following:

- Java Development Kit (JDK) 17.
- MySQL 8.x.
- Node.js and npm compatible with Angular 20.
- Git (optional, for cloning and version control).

The project was developed with Java 17, Spring Boot 4.0.8, Angular 20.3.x, Node.js 24.x, and npm 11.x.

## Configuration

The backend reads its database, email, and frontend URL settings from environment variables. **Do not commit real credentials or app passwords to Git.**

The relevant `application.properties` settings are:

```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/registration_db}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=${MAIL_USERNAME}
spring.mail.password=${MAIL_APP_PASSWORD}

app.frontend-url=${FRONTEND_URL:http://localhost:4200}
server.port=8081
```

For Gmail SMTP, use a Google App Password where required; do not use or publish your normal account password.

### Set environment variables in Windows CMD

Open a CMD terminal. Set the variables for that terminal session, replacing the example values with your own:

```cmd
set DB_URL=jdbc:mysql://localhost:3306/registration_db
set DB_USERNAME=your_mysql_username
set DB_PASSWORD=your_mysql_password
set MAIL_USERNAME=your_email@gmail.com
set MAIL_APP_PASSWORD=your_gmail_app_password
set FRONTEND_URL=http://localhost:4200
```

These `set` commands apply only to the current CMD window. If you start the backend from Eclipse, configure the same variables in the Eclipse Run Configuration environment settings.

## Run the backend

1. Ensure MySQL is running and the `registration_db` database exists.
2. Open a terminal in `email-registration-backend`.
3. Set the environment variables described above in that terminal.
4. Run:

```cmd
.\mvnw.cmd spring-boot:run
```

The backend starts at:

```text
http://localhost:8081
```

To build and run the backend tests/package:

```cmd
.\mvnw.cmd clean package
```

## Run the frontend

1. Open another terminal in `email-registration-frontend`.
2. Install dependencies:

```bash
npm install
```

3. Start Angular:

```bash
npm start
```

Open:

```text
http://localhost:4200
```

The frontend currently calls the backend at `http://localhost:8081`.

## Run tests and production builds

### Frontend

Run unit tests:

```bash
npm test
```

Create a production build:

```bash
npm run build
```

### Backend

Run tests and package the application:

```cmd
.\mvnw.cmd clean package
```

## Git and repository hygiene

Do not commit generated or machine-specific content such as:

- `node_modules/`
- `.angular/`
- `dist/`
- `target/`
- Eclipse workspace metadata such as `.metadata/`
- `.env` files or any file containing credentials

Keep source code, `pom.xml`, Maven wrapper scripts and configuration, `package.json`, and `package-lock.json` in version control.

## Notes and future improvements

- The current rate limiter uses in-memory storage. A shared store would be needed for consistent limits across multiple backend instances.
- `spring.jpa.hibernate.ddl-auto=update` is convenient for local development. A production deployment should use controlled database migrations.
- The current CORS configuration permits the local Angular origin `http://localhost:4200`; update it for the deployed frontend origin before production deployment.
- Configure production HTTPS, secure hosting, secret management, monitoring, and deployment-specific environment variables before exposing the application publicly.

## License

Add a license before distributing or reusing this project. No license is specified here.
