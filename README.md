# RegHub

> Multi-tenant SaaS backend for member registration — organizations manage staff, generate invitation links, and members self-register.

## What It Does

Organizations sign up, create staff accounts (admins and operators), and generate a shareable registration link. Members follow the link to self-register. The platform enforces strict tenant isolation: every resource is scoped to the caller's organization, derived from the JWT, not the URL.

## Key Design Decisions

- **Structural multi-tenancy** — `organizationId` comes from the JWT claim, never the URL path; every service query includes it explicitly, making horizontal escalation structurally impossible even with a valid token
- **Three JWT session types, three Spring Security filter chains** — `AUTHENTICATED`, `FIRST_LOGIN`, and `REGISTRATION` tokens each route to a dedicated filter chain; presenting the wrong token type to an endpoint silently fails auth and `@PreAuthorize` denies it, with no shared state between chains
- **Invitation-as-signed-token** — the link UUID is generated first, embedded as JWT `jti`, then persisted with that UUID as the primary key; the registration filter validates both the JWT signature and the DB record, so revoking the DB record invalidates the link even before the JWT expires
- **Factory methods and named mutations** — entities use `protected` constructors; all creation goes through static factories (`User.register()`, `Organization.register()`) and all state changes go through named methods that enforce invariants, making invalid state unrepresentable
- **One-way user state machine** — `PENDING → ACTIVE → DELETED`; PENDING users are forced through the `FIRST_LOGIN` chain to set a real password before gaining full access; DELETED is terminal
- **Real PostgreSQL in tests** — Testcontainers spins up PostgreSQL 16 for every test run, catching constraint violations and type-mapping issues that in-memory databases would miss

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 25, Spring Boot 4.0.2 (Web, Data JPA, Security, Validation, Actuator) |
| Database | PostgreSQL 16, Flyway migrations |
| Auth | Auth0 java-jwt 4.5.0 (HMAC256) |
| Observability | OpenTelemetry + Micrometer, Jaeger |
| Testing | JUnit 5, Testcontainers, JaCoCo (85% line coverage gate) |
| Frontend | React 19, TypeScript, Vite 6, Tailwind CSS v4 |

## Getting Started

**Prerequisites:** Java 25, Docker, Node.js 20+

```bash
# Start PostgreSQL and Jaeger
docker-compose up -d

# Run the API (http://localhost:8080)
./gradlew bootRun

# Run the frontend (http://localhost:5173)
cd frontend && npm install && npm run dev
```

## Testing

```bash
# Run all tests (requires Docker for Testcontainers)
./gradlew test

# Full check including 85% JaCoCo coverage gate
./gradlew check
```

## API Documentation

Springdoc OpenAPI is available at `http://localhost:8080/swagger-ui.html` when running locally.

## Architecture

See [TECHNICAL_OVERVIEW.md](./TECHNICAL_OVERVIEW.md) for a detailed breakdown of the security model, domain design, and known trade-offs.
