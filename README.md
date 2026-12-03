# Youth Football Club Management System

A professional management platform for youth football academies. It covers club and team management, players and guardians, training sessions and attendance, matches and convocations, player development, medical availability, and parent and player portals.

It is designed for the roles of a real academy (directors, coaches, medical staff, players and parents), with strict privacy rules, because the data belongs to minors. The full specification is in [docs/project-spec.txt](docs/project-spec.txt).

## Tech stack

- **Backend:** Java 25, Spring Boot 4.2, Spring Security, Spring Data JPA, Flyway, Maven
- **Database:** PostgreSQL 18
- **Tests:** JUnit 5, Mockito, Testcontainers
- **Frontend (planned):** React + TypeScript + Vite, installable as a PWA (browser, PC and phone)

## Running locally

Requirements: Java 25 or newer, and Docker Desktop (running).

```powershell
cd backend
./mvnw spring-boot:run
```

This runs with the `dev` profile: Spring Boot starts the PostgreSQL container from `backend/compose.yaml`, applies the Flyway migrations and creates a fictional demo club and admin account.

- API documentation (Swagger UI): http://localhost:8080/swagger-ui.html
- Health check: http://localhost:8080/actuator/health
- Demo login (development only): `admin@demo.local` / `DemoAdmin!2026`

### Logging in

```powershell
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"email":"admin@demo.local","password":"DemoAdmin!2026"}'
```

Send the returned `accessToken` as `Authorization: Bearer <token>`, for example to `GET /api/auth/me`. In Swagger UI, click **Authorize** and paste the token.

### Outside development

The `dev` profile is never on by default. Without it the app refuses to start unless `JWT_SECRET` is set: a Base64 key of at least 256 bits, for example from `openssl rand -base64 48`. The demo account is created only in `dev`.

Run the tests (they start a real PostgreSQL in Docker):

```powershell
cd backend
./mvnw test
```

## Project structure

```
backend/
  src/main/java/com/ruipatinha/youthfootball/
    config/  controller/  dto/  entity/  exception/  repository/  security/  service/
  src/main/resources/
    application.yml
    db/migration/      # Flyway SQL migrations
  compose.yaml         # local PostgreSQL 18
docs/
  project-spec.txt     # full specification
  adr/                 # architecture decisions
```

## Roadmap

The project follows the 12-phase roadmap in the spec. Phase 1 (project foundation) is in progress.
