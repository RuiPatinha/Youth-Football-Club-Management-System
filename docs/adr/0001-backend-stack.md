# ADR-0001: Backend stack (Java + Spring Boot instead of Python + FastAPI)

**Status:** Accepted
**Date:** 2026-12-03
**Deciders:** Rui Patinha

## Context

The first plan used Python + FastAPI + SQLAlchemy. The repo has a small FastAPI skeleton: one route, the settings, and the database session.

The new full specification (`docs/project-spec.txt`, 21 sections) asks for **Java, Spring Boot, Spring Security, Spring Data JPA, Maven, JUnit and Mockito**, with React + TypeScript on the frontend and PostgreSQL as the database.

What shapes the decision:
- The project is a **portfolio piece**, and the owner is learning **Java** on their course (the JavaBank exercises).
- Java 26 and IntelliJ IDEA are already installed. PostgreSQL 18 is installed and running.
- The system handles **children's personal and medical data** (GDPR), so mature security tools (role-based access, method-level permissions, audit logs) matter a great deal.
- Switching now costs almost nothing, because there is only one route of Python code.

## Decision

Use **Java + Spring Boot** for the backend, as the spec says. Replace the Python skeleton and keep the same layered structure (controller → service → repository → entity).

## Options considered

### Option A: Java + Spring Boot (chosen)

| Dimension | Assessment |
|---|---|
| Complexity | Medium. More setup, but Spring Initializr and conventions do most of it |
| Cost | Free |
| Scalability | High. Industry standard for large business systems |
| Familiarity | Growing. Matches what the course teaches |

**Pros:** It matches the spec and the course. Spring Security covers role-based access, method-level permissions and password hashing out of the box. JPA/Hibernate fits the large data model (around 40 tables). Spring Boot is in high demand in Portuguese job listings. JUnit, Mockito and Testcontainers give strong testing.
**Cons:** More boilerplate than Python. Slower to start and to rebuild.

### Option B: Keep Python + FastAPI

| Dimension | Assessment |
|---|---|
| Complexity | Low to medium |
| Cost | Free |
| Scalability | Good for this size |
| Familiarity | Some |

**Pros:** Less code, and quick to prototype.
**Cons:** It contradicts the spec. Role-based access and auditing would have to be built by hand or with smaller libraries. Less useful for the Java career path the course is building.

## Trade-off analysis

The main question is whether the project's job is to ship fast or to show professional Java engineering. The spec explicitly asks for the second. Python's speed advantage hardly matters at this stage, because almost no code exists yet. Spring Security's maturity counts for more, because the data belongs to minors.

## Consequences

- **Easier:** permissions per role (`@PreAuthorize`), validation, OpenAPI docs (springdoc), tests that use a real PostgreSQL (Testcontainers), and a coherent Java portfolio.
- **Harder:** more files per feature. Spring has a learning curve (dependency injection, JPA relationships, security filters).
- **To revisit:** keep Flyway migrations in sync with the entities. Consider multi-club support (a `club_id` on the main tables) from the start, so it isn't a painful migration later.

## Action items

1. [x] Remove the Python skeleton (`backend/app`, `requirements.txt`, `ruff.toml`, `.venv`, the ruff hook).
2. [x] Generate a Spring Boot project (Maven wrapper, Java 21 LTS or newer): Web, Data JPA, Security, Validation, PostgreSQL driver, Flyway, Actuator, springdoc-openapi, Testcontainers.
3. [x] Add `compose.yaml` with PostgreSQL (and optionally pgAdmin) for a repeatable dev database.
4. [x] Update CLAUDE.md with the Java package layout and coding rules.
5. [ ] Phase 1 of the roadmap: database connection, Flyway baseline, JWT login.
