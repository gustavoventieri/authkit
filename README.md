# AuthKit

An authentication and authorization API built with **Java 21 + Spring Boot**, applying **Clean Architecture**, **Hexagonal Architecture (Ports & Adapters)** and **Domain-Driven Design (DDD)** principles.

The project started as the authentication module of a larger financial platform and was extracted here as a **sample/portfolio project** to demonstrate how to structure an auth API that is robust, secure and decoupled from frameworks.

<p>
  <img src="https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Spring%20Boot-4.1-brightgreen?logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/Spring%20Security-JWT-6DB33F?logo=springsecurity&logoColor=white" alt="Spring Security"/>
  <img src="https://img.shields.io/badge/PostgreSQL-18-336791?logo=postgresql&logoColor=white" alt="PostgreSQL"/>
  <img src="https://img.shields.io/badge/Docker-ready-2496ED?logo=docker&logoColor=white" alt="Docker"/>
  <img src="https://img.shields.io/badge/Architecture-Hexagonal%20%2F%20DDD-blueviolet" alt="Architecture"/>
  <img src="https://img.shields.io/badge/License-MIT-yellow.svg" alt="License"/>
</p>

---

## Table of contents

- [About the project](#about-the-project)
- [Architecture](#architecture)
- [Tech stack](#tech-stack)
- [Features](#features)
- [Folder structure](#folder-structure)
- [Endpoints](#endpoints)
- [Security](#security)
- [Running locally](#running-locally)
- [API documentation](#api-documentation)
- [CI/CD](#cicd)
- [License](#license)

---

## About the project

**AuthKit** implements a complete stateless authentication flow with **JWT + rotating refresh tokens**, sign-up with **email verification via OTP code**, session control (individual revocation) and **role-based access control (RBAC)** through a custom annotation.

The goal is not just to "make login work", but to show how to organize a real-world API:

- Business rules isolated from any framework detail (Spring, JPA, JWT, etc. are just *infrastructure details*);
- Explicit use cases (one `UseCase` per operation) that are easy to test and read;
- Security considered end to end (`httpOnly` cookies, token hashing, CSRF, configurable bcrypt);
- CI/CD pipeline with build, static analysis (CodeQL) and container vulnerability scanning (Grype).

## Architecture

The project is a **multi-module Maven** build split into two clearly separated responsibilities, following Clean Architecture / Ports & Adapters:

```mermaid
flowchart TB
    subgraph framework["framework — Spring Boot"]
        direction TB
        Controllers["Controllers (REST)"] --> Config["Beans / Config"]
        Config --> Adapters["Adapters (in / out)"]
    end

    subgraph core["core — Domain + Use Cases"]
        direction TB
        Domain["domain — Rich entities (User, RefreshToken...)"]
        Application["application — Use Cases (port/in) + Services"]
        PortOut["port/out — Persistence / infrastructure contracts"]
        Application --> Domain
        Application --> PortOut
    end

    Adapters -- "implements port/in and port/out" --> core
```

- **`core`** — pure Java module (no Spring) containing the domain (`domain`), the business rules (`application/service`) and the contracts (`port/in` for use cases and `port/out` for infrastructure). It depends only on Lombok.
- **`framework`** — Spring Boot module responsible for *implementing* the contracts defined in `core`: REST controllers, JPA adapters, JWT generation/validation, email delivery, security configuration, global exception handling, etc.

This separation ensures that authentication rules (e.g. "an expired refresh token must be revoked", "the email must be verified before signing in") know nothing about Spring, the database or HTTP. They can be tested in isolation and even moved to another framework without rewriting the business logic.

## Tech stack

| Category          | Technology                                                      |
|-------------------|-----------------------------------------------------------------|
| Language          | Java 21                                                         |
| Framework         | Spring Boot 4.1 (Web MVC, Data JPA, Validation, Mail, Actuator) |
| Security          | Spring Security, JWT (`java-jwt` / Auth0), BCrypt, SHA-256      |
| Database          | PostgreSQL 18                                                   |
| ORM               | Hibernate / Spring Data JPA                                     |
| Email templates   | Thymeleaf                                                       |
| API documentation | springdoc-openapi + Scalar UI                                   |
| Build             | Maven (multi-module)                                            |
| Containerization  | Docker (multi-stage build)                                      |
| CI/CD             | GitHub Actions (CI, CodeQL, Grype, Deploy)                      |
| Boilerplate       | Lombok                                                          |

## Features

- **Sign up** with password hashing (BCrypt) and an **OTP code** sent by email for account verification.
- **Email verification** with the OTP code, activating the account and unlocking the mandatory MFA setup.
- **Mandatory TOTP MFA** (Google Authenticator, Microsoft Authenticator, Authy...): two-step login, QR code to link the app, single-use recovery codes, replay protection and lockout after 5 wrong codes. See [docs/mfa-totp.md](docs/mfa-totp.md) (in Portuguese).
- **MFA reset by an admin** for users who lost both their phone and recovery codes, with auditing, session revocation and an email notice.
- **Two-step sign in** (password + TOTP code), issuing a short-lived **access token (JWT)** and a long-lived **refresh token**, delivered through `httpOnly`/`secure`/`SameSite=Strict` cookies.
- **Password reset** with a code sent by email.
- **Session refresh** with rotation and validation of the refresh token against the hash stored in the database.
- **Logout** with revocation of the current refresh token.
- **Specific session revocation** (`DELETE /sessions/revoke/{sessionId}`), allowing users to end individual sessions (e.g. "sign out of another device").
- **Role-based access control (RBAC)** with a custom `@RequiredRole(...)` annotation, resolved by a custom `AuthorizationManager` registered via `@EnableMethodSecurity`, without relying solely on `@PreAuthorize` with SpEL.
- **Email notifications** for new logins (with IP and device) and account creation, using Thymeleaf templates.
- **Global exception handling** (`@RestControllerAdvice`) with a standardized error payload, including Spring Security's authentication/authorization entry points (`AuthenticationEntryPoint` / `AccessDeniedHandler`).

## Folder structure

```
authkit/
├── core/                              # Domain + business rules (framework-agnostic)
│   └── src/main/java/com/auth/api/core/
│       ├── auth/
│       │   ├── domain/                # RefreshToken, EmailVerificationToken...
│       │   └── application/
│       │       ├── port/in/           # Use cases (SignIn, SignUp, RefreshToken...)
│       │       ├── port/out/          # Persistence/infrastructure contracts
│       │       └── service/           # Business rule implementations
│       ├── user/
│       │   ├── domain/                # User
│       │   └── application/           # User use cases + services
│       └── shared/                    # Exceptions, enums (Roles), email, transaction
│
└── framework/                         # Infrastructure layer (Spring Boot)
    └── src/main/java/com/auth/api/framework/
        ├── auth/
        │   ├── adapter/port/in/web/   # AuthController, SessionController, MfaController...
        │   ├── adapter/port/out/      # JPA adapters (RefreshToken, EmailVerification...)
        │   ├── config/                # Use case beans
        │   └── utils/                 # JWT, hashing, BCrypt, token generation
        ├── user/                      # UserController + persistence adapters
        └── shared/
            ├── config/security/       # SecurityConfig, SecurityFilter, custom RBAC
            ├── config/openApi/        # Swagger/Scalar configuration
            └── handler/               # GlobalExceptionHandler
```

## Endpoints

All routes use the `/api/v1` context path.

| Method   | Route                             | Description                                               | Authentication     |
|----------|-----------------------------------|-----------------------------------------------------------|:------------------:|
| `POST`   | `/auth/sign-up`                   | Creates a user and sends an OTP code by email             | Public             |
| `POST`   | `/auth/verify-email`              | Verifies the OTP code and returns the MFA setup challenge | Public             |
| `POST`   | `/auth/sign-in`                   | Validates the password and returns an MFA challenge (`mfaToken`) | Public      |
| `POST`   | `/auth/password/forgot`           | Sends a password reset code by email                      | Public             |
| `POST`   | `/auth/password/verify`           | Checks whether a password reset code is valid             | Public             |
| `POST`   | `/auth/password/reset`            | Sets a new password using a valid reset code              | Public             |
| `POST`   | `/auth/mfa/totp/setup`            | Generates the TOTP secret and the authenticator QR code   | `mfaToken`         |
| `POST`   | `/auth/mfa/totp/setup/confirm`    | Confirms the first code, enables MFA and creates the session | `mfaToken`      |
| `POST`   | `/auth/mfa/totp/verify`           | Validates the TOTP code and creates the session           | `mfaToken`         |
| `POST`   | `/auth/mfa/recovery`              | Signs in with a recovery code                             | `mfaToken`         |
| `POST`   | `/admin/users/{userId}/mfa/reset` | Resets MFA for users who lost their phone and codes       | JWT + ADMIN + CSRF |
| `POST`   | `/sessions/refresh`               | Issues a new access token from the refresh token          | Public*            |
| `POST`   | `/sessions/logout`                | Revokes the current session and clears the cookies        | Public*            |
| `DELETE` | `/sessions/revoke/{sessionId}`    | Revokes a specific session of the authenticated user      | JWT                |
| `GET`    | `/users`                          | Sample endpoint restricted to `ADMIN`                     | JWT + RBAC         |

`*` These do not require the access token, but depend on a valid refresh token sent via cookie.

## Security

- **JWT (RS256, asymmetric key)** for the access token — the public key is exposed at `GET /api/v1/.well-known/jwks.json` (JWKS) and `GET /api/v1/.well-known/public-key.pem` so other services can validate the token, with `issuer`, `subject` (user id) and `role` as claims, and a configurable expiration time.
- **Opaque refresh token**, randomly generated and stored **only as a hash** (never in plain text) — the same pattern is applied to the email verification OTP code.
- **Mandatory TOTP MFA** (RFC 6238): secret encrypted with **AES-256-GCM** (`MFA_ENCRYPTION_KEY`), single-use login challenge with a 5-minute expiration and attempt limit, code reuse blocking, and recovery codes stored only as hashes. Details in [docs/mfa-totp.md](docs/mfa-totp.md) (in Portuguese).
- **BCrypt** password hashing with a *strength* configurable through an environment variable.
- **`httpOnly` + `secure` + `SameSite=Strict` cookies** for access and refresh tokens, mitigating XSS and CSRF in token delivery.
- **CSRF protection** in SPA mode (`csrf.spa()`): `XSRF-TOKEN` cookie + `X-XSRF-TOKEN` header, with exceptions only for the public authentication endpoints.
- **Optimistic locking** (`@Version`) on users, MFA challenges, TOTP secrets and recovery codes: concurrent requests cannot reuse the same challenge/code or overwrite each other's changes (409).
- **Refresh rejects inactive/unverified users** and revokes the session instead of renewing it for up to 30 days.
- **JWT public key (RS256)** for other services to validate the token via JWKS: see [docs/jwt-public-key.md](docs/jwt-public-key.md) (in Portuguese).
- Known security to-dos are tracked in [`docs/to-do/`](docs/to-do/).
- **Custom authentication filter** (`SecurityFilter extends OncePerRequestFilter`) that validates the JWT from the cookie and populates the `SecurityContext`.
- **Custom declarative RBAC**: the `@RequiredRole(Roles.ADMIN)` annotation is interpreted by an `AuthorizationManager` registered as a method interceptor (`AuthorizationManagerBeforeMethodInterceptor`).
- **Centralized authentication/authorization error handling**, without leaking internal details in responses.

## Running locally

### Prerequisites

- Java 21+
- Docker and Docker Compose
- An SMTP email account (e.g. Gmail with an app password) to send OTP codes and notifications

### Step by step

```bash
# 1. Clone the repository
git clone https://github.com/gustavoventieri/authkit.git
cd authkit

# 2. Configure the environment variables
cp framework/env.properties.example framework/env.properties
# edit framework/env.properties with your credentials (DB, JWT, SMTP...)
# set JWT_PRIVATE_KEY (required, see docs/jwt-public-key.md)
# and add the MFA key: MFA_ENCRYPTION_KEY=<output of: openssl rand -base64 32>

# 3. Start the PostgreSQL database
# (requires DB_NAME, DB_USER, DB_PASS and DB_PORT set in your shell)
docker compose up -d postgres

# 4. Run the application (via Maven Wrapper, inside the framework module)
cd framework
./mvnw spring-boot:run
```

The API starts at `http://localhost:8080/api/v1` (port configurable via `APP_PORT`).

Alternatively, you can build and run everything with Docker:

```bash
docker build -t authkit .
docker run --env-file framework/env.properties -p 8080:8080 authkit
```

## API documentation

With the application running, the interactive documentation (Scalar UI, based on OpenAPI) is available at:

```
http://localhost:8080/api/v1/scalar
```

## CI/CD

The project has a GitHub Actions pipeline (`.github/workflows/pipeline.yaml`), triggered on every push to `master`, that orchestrates:

- **CI** — Docker image build;
- **CodeQL** — static security analysis of the code;
- **Container Security (Grype)** — vulnerability scan of the generated Docker image;
- **Deploy** — final stage of the pipeline.

## License

Distributed under the MIT License. See the [`LICENSE`](LICENSE) file for details.
