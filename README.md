# Langualaxy

[![CI](https://github.com/UniqueElect/Langualaxy/actions/workflows/ci.yml/badge.svg)](https://github.com/UniqueElect/Langualaxy/actions/workflows/ci.yml)

![Logo](langualaxy%20front/src/assets/langualaxy_logo.jpeg)

A language-learning web app: learners take multiple-choice tests, practise vocabulary with picture flashcards grouped by theme, and download lesson materials. Built as my university diploma project; now being developed further as a portfolio project.

- **Backend:** REST API on Spring Boot (this README's main focus)
- **Frontend:** Vue 3 single-page app

## Features

- **Tests.** Create a test with questions and answer options on the "Create test" page, or with a single API request. Each attempt draws up to 10 random questions (configurable via `langualaxy.tests.questions-per-attempt`), and answers are checked on the server, so correct answers never reach the browser.
- **Flashcards.** Picture cards with a word, grouped by theme. Uploading a card with a new theme creates the theme automatically.
- **Lessons.** Upload, download and rename study files.
- **Themes.** Manage the themes that group flashcards.
- **Accounts and roles.** Register and log in to get an access token and a refresh token. Anyone can browse and take tests, logged-in users can also see flashcards, themes and files, and creating, editing or deleting content is for admins only.

## Architecture

A request goes through the JWT filter and then the usual layers down to MariaDB. Both containers run in Docker Compose, and Docker checks the app's health through Actuator.

```mermaid
flowchart LR
    subgraph clients[Clients]
        vue([Vue frontend])
        swagger([Swagger UI / Postman])
    end

    subgraph compose[Docker Compose]
        subgraph app[Spring Boot app]
            filter[JwtAuthFilter] --> ctrl[Controllers]
            ctrl --> svc[Services]
            svc --> repos[Repositories<br/>Spring Data JPA]
            flyway[Flyway]
            actuator[Actuator health]
        end
        db[(MariaDB)]
    end

    docker{{Docker engine}}

    vue -->|REST + JWT| filter
    swagger -->|REST + JWT| filter
    repos -->|JPA / Hibernate| db
    flyway -->|migrations on startup| db
    actuator -->|ping| db
    docker -.->|healthcheck<br/>GET /actuator/health| actuator
```

Every push and pull request to `main` runs the full test suite:

```mermaid
flowchart LR
    push([Push / PR to main]) --> gha[GitHub Actions]
    gha -->|mvn verify| unit[Unit tests<br/>Surefire]
    unit --> it[Integration tests<br/>Failsafe]
    it --> tc[(MariaDB in<br/>Testcontainers)]
```

## Under the hood

- **DTOs at the API boundary.** Responses are Java records, and create and update endpoints accept request DTOs instead of entities, so a client cannot set ids or relations directly.
- **No N+1 queries.** Starting a test takes three SQL queries no matter how many questions it has: an existence check, the questions, and all their answer options in one batch.
- **Persistence settings.** All `@ManyToOne` associations are lazy, `open-in-view` is disabled, and every service method runs in a transaction (read-only for queries). Deleting a test cascades to its questions and answer options.
- **Light file list.** The lessons list loads only file metadata through a JPQL constructor expression; file contents are read only on download.
- **Stateless JWT authentication.** Spring Security 6 with a custom `OncePerRequestFilter`. The client logs in and gets a short-lived access token (15 minutes) signed with HMAC-SHA256, then sends it as `Authorization: Bearer <token>`. There are no server sessions, and passwords are stored as BCrypt hashes. A missing or invalid token returns 401, and a valid token without the required role returns 403; both come back as Problem Details JSON from a custom `AuthenticationEntryPoint` and `AccessDeniedHandler`, like every other error.
- **Refresh tokens with rotation.** Login also returns a refresh token: 32 random bytes from `SecureRandom`, stored in the database and valid for 7 days. `POST /api/auth/refresh` exchanges it for a new access token and a new refresh token and deletes the old one, so each refresh token works only once. Logging out deletes the refresh token, and an unknown or expired one returns 401. An integration test covers the whole cycle: log in, refresh, then reuse the old token and get 401.
- **Optimistic locking.** Tests carry a `@Version` field. An edit based on stale data returns 409 Conflict instead of silently overwriting someone else's change.
- **Flyway migrations.** The schema lives in versioned SQL migrations; Hibernate only validates it on startup.
- **Consistent errors.** A global `@RestControllerAdvice` returns Problem Details JSON: a missing resource is a clear 404, an outdated edit is 409, and a wrong password is 401.
- **Tests and CI.** Unit tests with JUnit 5 and Mockito, web-layer tests with `@WebMvcTest` and MockMvc (including the security rules), and integration tests (`*IT`) against a real MariaDB in Testcontainers, sharing one container. Surefire runs the unit tests and Failsafe runs the integration tests; GitHub Actions runs `mvn verify` on every push and pull request to `main`.
- **Containerised.** A multi-stage Dockerfile builds the jar with Maven and runs it on a slim JRE image. Docker Compose starts the API together with MariaDB and waits for the database health check before starting the app. The app has its own health check too: Compose calls Spring Boot Actuator's `/actuator/health`, which also pings the database, so `docker compose ps` shows the app as unhealthy if the database goes down.
- **Profiles and logging.** `dev` is the default profile for local runs, and Docker Compose runs `prod`. SLF4J logs successful logins (INFO), failed logins (WARN) and unexpected errors (ERROR, while the client gets a generic 500); passwords and tokens never go into the logs.
- **API documentation.** springdoc-openapi generates an OpenAPI 3 spec from the controllers at runtime, and Swagger UI lets you call every endpoint from the browser, with an Authorize button for the JWT. Both are switched off in the `prod` profile.
- **Constructor injection** throughout, with no field `@Autowired`.

## Tech stack

| Layer | Technologies |
| --- | --- |
| Backend | Java 17, Spring Boot 3.2, Spring Web, Spring Data JPA / Hibernate, Spring Security 6, JWT (jjwt), Spring Boot Actuator, Maven |
| Database | MariaDB, Flyway |
| API docs | OpenAPI 3, springdoc-openapi, Swagger UI |
| Testing | JUnit 5, Mockito, MockMvc, Testcontainers |
| Containers | Docker (multi-stage build), Docker Compose |
| Frontend | Vue 3, Vue Router, Bootstrap 5 |

## Project structure

```
langualaxy/            Spring Boot backend
  src/main/java/com/langualaxy/
    controller/        REST controllers
    service/           business logic and transactions
    repository/        Spring Data JPA repositories
    entity/            JPA entities
    dto/, request/     response and request models
    mapper/            entity <-> DTO mapping
    exception/         custom exceptions and the global error handler
    security/          JWT authentication filter
    config/            security, CORS, OpenAPI and configuration properties
  src/main/resources/db/migration/   Flyway migrations
  Dockerfile           multi-stage build: Maven -> JRE image
  docker-compose.yml   API + MariaDB, both with health checks
langualaxy front/      Vue 3 frontend
```

## Getting started

### Prerequisites

- Docker, for the quick start
- JDK 17+ and MariaDB (or Docker for the database), to run the backend from your IDE
- Node.js 18+, for the frontend

### Quick start: Docker Compose

```bash
cd langualaxy
cp .env.example .env    # fill in DB_PASSWORD, JWT_SECRET and, optionally, the ADMIN_* variables (see step 2)
docker compose up --build
```

This builds the backend image, starts MariaDB with a persistent volume and runs the API on `http://localhost:8080` with the `prod` profile. Inside Compose the app reaches the database by its service name, so `DB_URL` from `.env` is overridden. Run `docker compose ps` to check that both containers are `healthy`. Stop everything with `docker compose down`; add `-v` to delete the database volume as well.

To run the backend from your IDE instead, follow steps 1 and 2.

### 1. Start the database

```bash
docker run --name langualaxy-db \
  -e MARIADB_ROOT_PASSWORD=change-me \
  -e MARIADB_DATABASE=langualaxy \
  -p 3306:3306 \
  -v langualaxy-data:/var/lib/mysql \
  -d mariadb:11
```

### 2. Configure and run the backend

```bash
cd langualaxy
cp .env.example .env    # then fill in the variables below
./mvnw spring-boot:run  # on Windows: mvnw.cmd spring-boot:run
```

| Variable | Example |
| --- | --- |
| `DB_URL` | `jdbc:mariadb://localhost:3306/langualaxy?useUnicode=true&characterEncoding=utf8` |
| `DB_PASSWORD` | the root password you set for MariaDB |
| `JWT_SECRET` | a random Base64 key of 32 bytes, used to sign tokens (see below) |
| `ADMIN_USERNAME` | optional: `admin` |
| `ADMIN_EMAIL` | optional: `admin@example.com` |
| `ADMIN_PASSWORD` | optional: a password for the admin account |

If `ADMIN_USERNAME` is set, the app creates that admin account on startup, unless it already exists. Accounts created through `/api/auth/register` always get the regular user role.

Generate `JWT_SECRET` once and keep it out of Git:

```bash
openssl rand -base64 32    # Linux, macOS, Git Bash
```

```powershell
# Windows PowerShell
$b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
```

The app will not start without it. The API starts on `http://localhost:8080` with the `dev` profile, and Flyway creates the tables on first run.

### 3. Run the frontend

```bash
cd "langualaxy front"
npm install
npm run serve
```

Start the backend first: the Vue dev server then runs on `http://localhost:8081`, which is the origin the backend allows for CORS.

### 4. Log in as admin and add a test

The frontend has no login page yet, and only admins can create tests, so for now use the API with the admin account from your `.env`.

The easiest way is Swagger UI at `http://localhost:8080/swagger-ui.html` (switched off in `prod`, so not in the Compose quick start):

1. Call `POST /api/auth/login` with the admin username and password and copy `accessToken` from the response.
2. Click **Authorize** and paste the token, without the `Bearer ` prefix.
3. Call `POST /api/tests`; the token is now sent with every request.

Or do the same with curl. First log in:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{ "username": "admin", "password": "<ADMIN_PASSWORD>" }'
# → { "accessToken": "eyJhbGciOiJIUzI1NiJ9...", "refreshToken": "Xk3..." }
```

Then send the access token with the request:

```bash
curl -X POST http://localhost:8080/api/tests \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <accessToken>" \
  -d '{
        "name": "Present Simple",
        "questions": [
          {
            "text": "She ___ to school every day.",
            "options": [
              { "text": "go", "correct": false },
              { "text": "goes", "correct": true }
            ]
          }
        ]
      }'
```

### Running the tests

```bash
cd langualaxy
./mvnw test     # unit and web-layer tests
./mvnw verify   # everything, including the integration tests (Docker must be running)
```

## API overview

Interactive docs for every endpoint, with request and response schemas, are in Swagger UI at `http://localhost:8080/swagger-ui.html`; the raw OpenAPI spec is at `/v3/api-docs`. Both are switched off in the `prod` profile, so use them when running the backend from your IDE.

Access rules:

- **No token:** register, log in, read tests (`GET /api/tests/**`), submit answers (`POST /api/tests/{id}/submit`) and check health (`GET /actuator/health`).
- **Any logged-in user:** also read flashcards, themes, questions and files.
- **Admin only:** every other `POST`, every `.../delete/...` endpoint, and `/api/users`.

Send the access token as `Authorization: Bearer <token>`. Without it a protected endpoint returns 401; with a user token on an admin endpoint it returns 403. The access token expires after 15 minutes; get a new pair with `POST /api/auth/refresh` and `{ "refreshToken": "..." }`.

| Resource | Base path | Notable endpoints |
| --- | --- | --- |
| Auth | `/api/auth` | `POST /register` creates an account (409 if the username or email is taken); `POST /login` returns `{ "accessToken": "...", "refreshToken": "..." }` (401 on a wrong username or password); `POST /refresh` exchanges a refresh token for a new pair (401 if it is unknown or expired); `POST /logout` deletes the refresh token (204) |
| Users | `/api/users` | admin only: `GET /all`, `GET /get/{id}` |
| Tests | `/api/tests` | `POST /api/tests` creates a test with its questions and options; `POST /edit/{id}` renames a test and needs its current `version` (409 if it is outdated); `GET /{id}/start` returns up to 10 random questions without correct answers; `POST /{id}/submit` checks the answers and returns the ids of correctly answered questions |
| Questions | `/api/questions` | create, read and update single questions |
| Answer options | `/api/test-options` | `GET /question/{questionId}` lists the options of a question |
| Flashcards | `/api/flashcards` | `POST /create` is a multipart upload of theme, word and image; `GET /get/{themeId}` lists the cards of a theme |
| Themes | `/api/themes` | |
| Files | `/api/files` | `POST /upload` is a multipart upload; `GET /all` returns metadata only; `GET /{id}` downloads a file |
