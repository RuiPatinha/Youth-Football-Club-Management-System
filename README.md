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

Spring Boot starts the PostgreSQL container from `backend/compose.yaml` and applies the Flyway migrations. The health check is at http://localhost:8080/actuator/health.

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
