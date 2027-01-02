# Olimpo Back

An authentication and authorization API built with **Java 21 + Spring Boot**, applying **Clean Architecture**, **Hexagonal Architecture (Ports & Adapters)** and **Domain-Driven Design (DDD)** principles.

The project started as the authentication module of a larger financial platform and was extracted here as a **sample/portfolio project** to demonstrate how to structure an auth API that is robust, secure and decoupled from frameworks.

It is the back-end of **Olimpo**, a single access point to the platforms a company uses. The web app lives in [olimpo-front](https://github.com/gustavoventieri/olimpo-front).

<p>
  <img src="https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Spring%20Boot-4.1-brightgreen?logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/Spring%20Security-JWT-6DB33F?logo=springsecurity&logoColor=white" alt="Spring Security"/>
  <img src="https://img.shields.io/badge/PostgreSQL-18-336791?logo=postgresql&logoColor=white" alt="PostgreSQL"/>
  <img src="https://img.shields.io/badge/Redis-8-DC382D?logo=redis&logoColor=white" alt="Redis"/>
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
- [Hub and access control](#hub-and-access-control)
- [Security](#security)
- [Access token revocation (blacklist)](#access-token-revocation-blacklist)
- [Configuration](#configuration)
- [Running locally](#running-locally)
- [Tests](#tests)
- [API documentation](#api-documentation)
- [CI/CD](#cicd)
- [License](#license)

---

## About the project

**Olimpo Back** implements a complete authentication flow with **short-lived JWT access tokens + refresh token sessions**, **admin-created accounts** with a temporary password changed on first sign in, mandatory **TOTP MFA**, session control (list and revoke sessions, with immediate access token revocation through a **Redis blacklist**) and a **hub** that shows each user the links they can access, combining **dynamic roles (RBAC)**, **permissions** and **attribute rules (ABAC)**.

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
| Migrations        | Flyway                                                          |
| ORM               | Hibernate / Spring Data JPA                                     |
| Token blacklist   | Redis 8 (Spring Data Redis / Lettuce)                           |
| Email templates   | Thymeleaf                                                       |
| API documentation | springdoc-openapi + Scalar UI                                   |
| Tests             | JUnit 6, Mockito, Testcontainers                                |
| Build             | Maven (multi-module)                                            |
| Containerization  | Docker (multi-stage build)                                      |
| CI/CD             | GitHub Actions (CI, CodeQL, Grype, Deploy)                      |
| Boilerplate       | Lombok                                                          |

## Features

- **Admin-created accounts** (public sign up is disabled): the admin gets a random temporary password to share, and the user must change it right after setting up MFA. Until then the access token carries a `pwd_change` claim and only `GET /me` and `POST /me/password` answer (403 `Password change required` elsewhere).
- Passwords hashed with BCrypt. Public sign up with an email OTP code is still in the code, commented out, in case it's needed again.
- **Email verification** with the OTP code, activating the account and unlocking the mandatory MFA setup.
- **Mandatory TOTP MFA** (Google Authenticator, Microsoft Authenticator, Authy...): two-step login, QR code to link the app, single-use recovery codes, replay protection and lockout after a configurable number of wrong codes (`MFA_CHALLENGE_MAX_ATTEMPTS`).
- **MFA reset by an admin** for users who lost both their phone and recovery codes, with auditing, session revocation and an email notice.
- **Two-step sign in** (password + TOTP code), issuing a short-lived **access token (JWT)** and a long-lived **refresh token**, delivered through `httpOnly`/`secure`/`SameSite=Strict` cookies.
- **Password reset** with a code sent by email. Resetting the password **ends every session** of the user.
- **Session refresh** validating the refresh token against the hash stored in the database.
- **Logout** revoking the current session and its access tokens.
- **Session listing and revocation** (`GET /sessions`, `DELETE /sessions/revoke/{sessionId}`), allowing users to see their devices and end individual sessions (e.g. "sign out of another device").
- **Access token blacklist** in Redis: a revoked session stops working immediately, not only when its access token expires. Can be turned off with `BLACK_LIST_ENABLED=false`.
- **Hub** (`GET /hub`): after signing in, each user gets the links they can access, based on their role and permissions.
- **Dynamic roles and permissions** stored in the database and managed by admins: create, rename and delete roles, permissions and links, assign a role to a user and grant/revoke permissions.
- **Permissions in the JWT** (`permissions` claim), so other services can authorize with the token alone.
- **Role-based access control (RBAC)** with a custom `@RequiredRole(...)` annotation, resolved by a custom `AuthorizationManager` registered via `@EnableMethodSecurity`, without relying solely on `@PreAuthorize` with SpEL.
- **Email notifications** for new logins (with IP and device) and account creation, using Thymeleaf templates.
- **Global exception handling** (`@RestControllerAdvice`) with a standardized error payload, including Spring Security's authentication/authorization entry points (`AuthenticationEntryPoint` / `AccessDeniedHandler`).

## Folder structure

```
olimpo-back/
├── core/                              # Domain + business rules (framework-agnostic)
│   └── src/main/java/com/auth/api/core/
│       ├── auth/
│       │   ├── domain/                # RefreshToken, EmailVerificationToken, TokenPolicy...
│       │   └── application/
│       │       ├── port/in/           # Use cases (SignIn, SignUp, RefreshToken...)
│       │       ├── port/out/          # Persistence/infrastructure contracts
│       │       └── service/           # Business rule implementations
│       ├── access/
│       │   ├── domain/                # Role, Permission, Link, LinkAccessPolicy (RBAC + ABAC)
│       │   └── application/           # Hub, role/permission/link management use cases
│       ├── user/
│       │   ├── domain/                # User
│       │   └── application/           # User persistence ports
│       └── shared/                    # Exceptions, enums (MfaStatus), email, transaction
│
└── framework/                         # Infrastructure layer (Spring Boot)
    └── src/main/java/com/auth/api/framework/
        ├── auth/
        │   ├── adapter/port/in/web/   # AuthController, SessionController, MfaController...
        │   ├── adapter/port/out/      # JPA adapters + Redis/no-op access token blacklist
        │   ├── config/                # Use case beans
        │   └── utils/                 # JWT, hashing, BCrypt, token generation
        ├── access/                    # HubController, admin controllers, JPA adapters
        ├── user/                      # User persistence adapters
        └── shared/
            ├── config/security/       # SecurityConfig, SecurityFilter, custom RBAC
            ├── config/openApi/        # Swagger/Scalar configuration
            └── handler/               # GlobalExceptionHandler

framework/src/main/resources/
├── application.yaml                   # Common configuration (every value comes from env)
├── application-development.yaml       # SQL logs, API docs enabled
├── application-production.yaml        # No SQL logs, no API docs, no error details
├── db/migration/                      # Flyway migrations (V1__baseline_schema.sql...)
└── templates/                         # Thymeleaf email templates
```

## Endpoints

All routes use the `/api/v1` context path.

| Method   | Route                             | Description                                               | Authentication     |
|----------|-----------------------------------|-----------------------------------------------------------|:------------------:|
| `POST`   | `/auth/sign-in`                   | Validates the password and returns an MFA challenge (`mfaToken`) | Public      |
| `POST`   | `/auth/password/forgot`           | Sends a password reset code by email                      | Public             |
| `POST`   | `/auth/password/verify`           | Checks whether a password reset code is valid             | Public             |
| `POST`   | `/auth/password/reset`            | Sets a new password using a valid reset code              | Public             |
| `POST`   | `/auth/mfa/totp/setup`            | Generates the TOTP secret and the authenticator QR code   | `mfaToken`         |
| `POST`   | `/auth/mfa/totp/setup/confirm`    | Confirms the first code, enables MFA and creates the session | `mfaToken`      |
| `POST`   | `/auth/mfa/totp/verify`           | Validates the TOTP code and creates the session           | `mfaToken`         |
| `POST`   | `/auth/mfa/recovery`              | Signs in with a recovery code                             | `mfaToken`         |
| `GET`    | `/me`                             | Authenticated user: name, email, role and permissions     | JWT                |
| `POST`   | `/me/password`                    | Changes your password (checks the current one; signs out every session) | JWT + CSRF |
| `GET`    | `/hub`                            | Links the authenticated user can access                   | JWT                |
| `GET`    | `/admin/users`                    | Lists users, newest first (`search` by name or email, `page` from 0, `size` up to 100) | JWT + ADMIN |
| `POST`   | `/admin/users`                    | Creates a verified user with a random temporary password (returned once) | JWT + ADMIN + CSRF |
| `POST`   | `/admin/users/{userId}/password/reset` | Sets a new temporary password and signs the user out everywhere (not your own) | JWT + ADMIN + CSRF |
| `POST`   | `/admin/users/{userId}/mfa/reset` | Resets MFA for users who lost their phone and codes       | JWT + ADMIN + CSRF |
| `GET`    | `/admin/roles`                    | Lists roles                                               | JWT + ADMIN        |
| `POST`   | `/admin/roles`                    | Creates a role                                            | JWT + ADMIN + CSRF |
| `PUT`    | `/admin/roles/{roleId}`           | Renames a role (not `ADMIN` / `USER`)                     | JWT + ADMIN + CSRF |
| `DELETE` | `/admin/roles/{roleId}`           | Deletes a role (not `ADMIN` / `USER`, nor one in use)     | JWT + ADMIN + CSRF |
| `PUT`    | `/admin/users/{userId}/role`      | Changes a user's role (not your own)                      | JWT + ADMIN + CSRF |
| `GET`    | `/admin/permissions`              | Lists permissions                                         | JWT + ADMIN        |
| `POST`   | `/admin/permissions`              | Creates a permission                                      | JWT + ADMIN + CSRF |
| `PUT`    | `/admin/permissions/{permissionId}` | Renames a permission                                    | JWT + ADMIN + CSRF |
| `DELETE` | `/admin/permissions/{permissionId}` | Deletes a permission (and removes it from users and links) | JWT + ADMIN + CSRF |
| `GET`    | `/admin/users/{userId}/permissions` | Lists a user's permissions                              | JWT + ADMIN        |
| `POST`   | `/admin/users/{userId}/permissions` | Grants a permission to a user                           | JWT + ADMIN + CSRF |
| `DELETE` | `/admin/users/{userId}/permissions/{permission}` | Revokes a permission from a user           | JWT + ADMIN + CSRF |
| `GET`    | `/admin/links`                    | Lists every link, with its roles and permissions          | JWT + ADMIN        |
| `POST`   | `/admin/links`                    | Creates a link (optional one-word `tag`, e.g. `Finance`)                                            | JWT + ADMIN + CSRF |
| `PUT`    | `/admin/links/{linkId}`           | Updates a link                                            | JWT + ADMIN + CSRF |
| `DELETE` | `/admin/links/{linkId}`           | Deletes a link                                            | JWT + ADMIN + CSRF |
| `POST`   | `/sessions/refresh`               | Issues a new access token from the refresh token          | Public*            |
| `POST`   | `/sessions/logout`                | Revokes the current session and clears the cookies        | Public*            |
| `GET`    | `/sessions`                       | Lists the active sessions (devices), flagging the current one | JWT            |
| `DELETE` | `/sessions/revoke/{sessionId}`    | Revokes a specific session of the authenticated user      | JWT + CSRF         |

`*` These do not require the access token, but depend on a valid refresh token sent via cookie.

## Hub and access control

Roles, permissions and links live in the database and are managed by admins through `/admin/...`.

- **Role** — every user has exactly one (`ADMIN`, `USER` or any role an admin creates). `ADMIN` and `USER` are system roles: they cannot be renamed or deleted, `ADMIN` can access everything and `USER` is the default for new accounts. Names are stored in upper case.
- **Permission** — a user can have many (e.g. `arts`, `financial`). Names are stored in lower case.
- **Link** — a name, an `http`/`https` URL, a description, an `active` flag and two optional lists: the **roles** and the **permissions** that can see it.

`GET /hub` returns the active links the user can access. The rule lives in `LinkAccessPolicy`:

```
visible = link is active                                   (requirements: ABAC, every one must pass)
      AND ( user is ADMIN                                  (grants: any one is enough)
         OR user's role ∈ link roles
         OR user has any of the link permissions )
```

Example with `financial.com` (permission `financial`), `arts.com` (permission `arts`) and `portal.com` (role `USER`):

| User                              | Hub                                      |
|-----------------------------------|------------------------------------------|
| `ADMIN`                           | `financial.com`, `arts.com`, `portal.com` |
| `USER` + `arts`                   | `arts.com`, `portal.com`                 |
| `USER` + `financial`              | `financial.com`, `portal.com`            |
| `USER` + `arts`, `financial`      | all three                                |
| `USER` without permissions        | `portal.com`                             |

A link without roles and permissions is shown only to admins. New attributes (network, time window, department...) are added as requirements in `LinkAccessPolicy`.

**Where changes take effect:** the hub reads the role and permissions from the database, so it reflects an admin's change immediately. The access token carries `role` and `permissions` for other services, and is updated on its next refresh (within `JWT_EXPIRATION_TIME`).

**Other services** (e.g. `financial.com`) should validate the access token with the JWKS and check the claims themselves: the hub only shows links, it does not protect the target sites. A token with `role: ADMIN` must be treated as having every permission.

## Security

- **JWT (RS256, asymmetric key)** for the access token — the public key is exposed at `GET /api/v1/.well-known/jwks.json` (JWKS) and `GET /api/v1/.well-known/public-key.pem` so other services can validate the token, with `iss`, `sub` (user id), `role`, `permissions`, `sid` (session id) and `iat` as claims, and a configurable expiration time. Tokens missing any of these claims are rejected.
- **Opaque refresh token**, randomly generated and stored **only as a hash** (never in plain text) — the same pattern is applied to the email verification OTP code.
- **Mandatory TOTP MFA** (RFC 6238): secret encrypted with **AES-256-GCM** (`MFA_ENCRYPTION_KEY`), single-use login challenge with a configurable expiration and attempt limit, code reuse blocking, and recovery codes stored only as hashes.
- **BCrypt** password hashing with a *strength* configurable through an environment variable.
- **Password policy** on password change and reset (temporary passwords are generated to match it): 8 to 72 characters (and at most 72 bytes, the BCrypt limit) with an uppercase letter, a lowercase letter, a number and a special character.
- **`httpOnly` + `secure` + `SameSite=Strict` cookies** for access and refresh tokens, mitigating XSS and CSRF in token delivery.
- **CSRF protection** in SPA mode (`csrf.spa()`): `XSRF-TOKEN` cookie + `X-XSRF-TOKEN` header, with exceptions only for the public authentication endpoints.
- **Optimistic locking** (`@Version`) on users, MFA challenges, TOTP secrets and recovery codes: concurrent requests cannot reuse the same challenge/code or overwrite each other's changes (409).
- **Refresh rejects inactive/unverified users** and revokes the session instead of renewing it until it expires (`SESSION_EXPIRATION_TIME`).
- **Custom authentication filter** (`SecurityFilter extends OncePerRequestFilter`) that verifies the JWT from the cookie once, checks the blacklist and populates the `SecurityContext`.
- **Fail-closed revocation**: if the blacklist cannot be reached, requests are refused with `503` instead of letting a possibly revoked token through.
- **Safe hub links**: only absolute `http`/`https` URLs are accepted, so a link can never be a `javascript:` or `data:` payload executed by whoever clicks it.
- **Custom declarative RBAC**: the `@RequiredRole(RoleDomain.ADMIN)` annotation is interpreted by an `AuthorizationManager` registered as a method interceptor (`AuthorizationManagerBeforeMethodInterceptor`).
- **Centralized authentication/authorization error handling**, without leaking internal details in responses.

## Access token revocation (blacklist)

Access tokens are stateless JWTs, so on their own they stay valid until they expire. To make revocation immediate, every access token carries the id of its session (`sid`, the refresh token's `publicId`) and the API keeps a blacklist in Redis:

| Key                       | Value                          | Rejects                                                       |
|---------------------------|--------------------------------|---------------------------------------------------------------|
| `blacklist:session:{sid}` | `1`                            | every access token of that session                            |
| `blacklist:user:{userId}` | epoch second of the revocation | every access token of the user with `iat` up to that second   |

Both keys expire after `JWT_EXPIRATION_TIME`: by then every affected token has expired on its own.

| Flow                        | Database (refresh token) | Blacklist (access token)  |
|-----------------------------|--------------------------|---------------------------|
| Logout                      | revokes the session      | `blacklist:session:{sid}` |
| Revoke a session            | revokes the session      | `blacklist:session:{sid}` |
| Refresh by an inactive user | revokes the session      | `blacklist:session:{sid}` |
| Admin MFA reset             | revokes every session    | `blacklist:user:{userId}` |
| Password reset              | revokes every session    | `blacklist:user:{userId}` |

Design decisions:

- **The blacklist is written before the database.** If Redis fails, the request gets `503` and nothing changes, so it can simply be retried. If the database fails afterwards, the only side effect is an extra revocation that expires with the access token.
- **Fail-closed.** If Redis is unreachable while the blacklist is enabled, authenticated requests get `503` instead of passing unchecked.
- **Toggle.** `BLACK_LIST_ENABLED=false` swaps in a no-op adapter: Redis is not needed (nor checked by `/actuator/health`), and revoked sessions keep their current access token until it expires.

## Configuration

### Environment variables

Every value comes from environment variables (or `framework/env.properties`, imported on boot) and **none has a fallback default**: a missing variable fails the boot instead of running with a silent value. [`framework/env.properties.example`](framework/env.properties.example) lists all of them.

| Variable | Description |
|----------|-------------|
| `APP_NAME` | Application name (API docs, emails) |
| `APP_PORT` | HTTP port |
| `CORS_ALLOWED_ORIGINS` | Comma-separated front-end origins allowed to call the API with cookies (e.g. `http://localhost:3000`) |
| `APP_FRONTEND_URL` | Front-end address (e.g. `https://olimpo.example.com`). Emails load the logo from `/email/olimpo-logo.png` there and link to its sign-in page |
| `COOKIE_DOMAIN` | Domain of the session and `XSRF-TOKEN` cookies. Empty = API host only; with `app.example.com` + `api.example.com` use `example.com` |
| `EDGE_AUTH_SECRET` | Secret Cloudflare sends in the `X-Edge-Auth` header (Transform Rule). When it matches, the client IP comes from `CF-Connecting-IP`. Empty = off, the IP comes from the connection |
| `APP_PROFILE` | Spring profile: `development` or `production` |
| `APP_CONTACT_NAME`, `APP_CONTACT_EMAIL`, `APP_CONTACT_URL`, `APP_REPOSITORY_URL` | Contact and repository shown in the API docs |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASS` | PostgreSQL connection |
| `DB_SCHEMA` | Schema of the tables (e.g. `DataWarehouse`); created by Flyway if missing, upper case preserved |
| `BLACK_LIST_ENABLED` | `true` / `false` — enables the access token blacklist |
| `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASS` | Redis connection |
| `JWT_PRIVATE_KEY` | RSA private key (PKCS#8 PEM, `\n` escaped); empty = ephemeral key pair (development only) |
| `JWT_KEY_ID` | `kid` published in the JWKS and in the token header |
| `JWT_ISSUER` | Token issuer |
| `JWT_EXPIRATION_TIME` | Access token lifetime (e.g. `5m`) |
| `SESSION_EXPIRATION_TIME` | Session / refresh token lifetime (e.g. `30d`) |
| `MFA_CHALLENGE_EXPIRATION_TIME` | MFA challenge lifetime (e.g. `5m`) |
| `MFA_CHALLENGE_MAX_ATTEMPTS` | Wrong codes accepted per MFA challenge |
| `EMAIL_CODE_EXPIRATION_TIME` | Lifetime of email codes (verification and password reset) |
| `EMAIL_CODE_RESEND_INTERVAL` | Minimum interval between two verification codes for the same account (e.g. `60s`) |
| `BCRYPT_FACTOR` | BCrypt strength |
| `EMAIL_PROVIDER` | How emails are sent: `smtp` or `resend` (each one reads only its own variables) |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` | SMTP server (`EMAIL_PROVIDER=smtp`) |
| `RESEND_API_KEY`, `RESEND_FROM` | [Resend](https://resend.com) API key and sender, from a domain verified in Resend (`EMAIL_PROVIDER=resend`) |
| `MFA_ENCRYPTION_KEY` | AES-256 key (Base64, 32 bytes) encrypting the TOTP secrets |
| `MFA_ISSUER` | Name shown in the authenticator app |

### Profiles

|                              | `development`  | `production`                          |
|------------------------------|----------------|---------------------------------------|
| SQL in the logs              | yes, formatted | no                                    |
| API docs (Scalar / OpenAPI)  | enabled        | disabled                              |
| Health details               | always         | never                                 |
| Error message in responses   | yes            | no message, stack trace or exception  |
| Flyway `clean`               | default        | blocked                               |

### Database migrations (Flyway)

The schema is managed by **Flyway** (`framework/src/main/resources/db/migration`) and Hibernate only validates it (`ddl-auto: validate`). Any entity change needs a new migration, e.g. `V2__add_something.sql`.

`baseline-on-migrate` is enabled, so a database created before Flyway (by the old `ddl-auto: update`) is marked as `V1` instead of being recreated.

## Running locally

### Prerequisites

- Java 21+
- Docker and Docker Compose
- An SMTP email account (e.g. Gmail with an app password) to send OTP codes and notifications

### Step by step

```bash
# 1. Clone the repository
git clone https://github.com/gustavoventieri/olimpo-back.git
cd olimpo-back

# 2. Configure the environment variables
cp framework/env.properties.example framework/env.properties
# edit framework/env.properties with your credentials (DB, JWT, SMTP...)
# and add the MFA key: MFA_ENCRYPTION_KEY=<output of: openssl rand -base64 32>

# 3. Start PostgreSQL and Redis
docker compose --env-file framework/env.properties up -d

# 4. Run the application (via Maven Wrapper, inside the framework module)
cd framework
./mvnw spring-boot:run
```

The API starts at `http://localhost:8080/api/v1` (port configurable via `APP_PORT`).

Alternatively, you can build and run everything with Docker:

```bash
docker build -t olimpo-back .
docker run --env-file framework/env.properties -p 8080:8080 olimpo-back
```

## Tests

```bash
cd framework
./mvnw clean install -f ../pom.xml
```

- **`core`** — unit tests (JUnit + Mockito) for the use cases, e.g. the blacklist being written before the database and nothing changing when Redis is down.
- **`framework`** — the Redis blacklist adapter and the full application context run against **Testcontainers** (PostgreSQL and Redis), so Docker is required. They never touch the development database.

## API documentation

With the application running on the `development` profile, the interactive documentation (Scalar UI, based on OpenAPI) is available at:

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
