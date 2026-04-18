# RegHub — Technical Overview

---

## What It Is

A **multi-tenant SaaS backend** for member registration. Organizations sign up, manage their staff (admins/operators), generate invitation links, and members self-register through those links. Registry integration is the end goal but not yet implemented.

---

## Technology Stack

| Layer | Technology | Version |
|-------|-----------|---------|
| Runtime | Java | 25 |
| Framework | Spring Boot (Web, Data JPA, Security, Validation, Actuator) | 4.0.2 |
| Database | PostgreSQL | 16 |
| Migrations | Flyway | via Spring Boot |
| Auth | Auth0 java-jwt (HMAC256) | 4.5.0 |
| Build | Gradle | — |
| Testing | JUnit 5 + Testcontainers | — |
| Observability | OpenTelemetry + Micrometer | — |
| Format Enforcement | Spotless (Google Java Format) | — |
| Coverage | JaCoCo (85% line minimum) | — |

**Why these choices?**

- **Spring Boot 4 + Java 25** — latest major revision; virtual threads and modern language features available even if not fully exploited here yet
- **Auth0 java-jwt over Spring Security OAuth2** — deliberate choice for lightweight, manual JWT control; avoids the complexity of OAuth2 server setup for an MVP where token semantics are custom
- **Testcontainers** — real PostgreSQL in tests instead of H2, catching constraint violations and type-mapping issues that in-memory DBs would miss
- **Flyway over Liquibase** — simpler SQL-based migrations, no XML ceremony, clear audit trail

---

## Architecture

### Multi-Tenancy

Every resource is scoped to `organizationId`. The ID comes from the JWT claim, not the URL. Services enforce isolation explicitly — every query includes `findByIdAndOrganizationId()`. This prevents horizontal escalation even if a valid token leaks or a bug in routing is introduced.

### Three JWT Session Types

A single signing key, but the `session` claim encodes what the token grants:

| Session Type | Issued when | Grants access to |
|---|---|---|
| `AUTHENTICATED` | Normal login (ACTIVE user) | All `/v1/**` |
| `FIRST_LOGIN` | Login with PENDING user | Only `POST /v1/users/{id}/change-password` |
| `REGISTRATION` | Link creation | Only `POST /v1/register` |

### Three Spring Security Filter Chains

Each chain is independently ordered and matches a distinct URL pattern. The key design insight: if a request arrives with the wrong session type, the filter simply doesn't authenticate it — no error thrown — and `@PreAuthorize` denies it downstream. This gives clean separation of concerns.

```
/v1/users/*/change-password  →  SetupChain        (FirstLoginTokenFilter)
/v1/register                 →  RegistrationChain  (RegistrationTokenFilter)
/v1/**                       →  MainChain          (AuthenticatedTokenFilter)
```

The registration chain additionally validates the link against the database (calls `LinkService.findById()`) so a revoked link is rejected even if the JWT itself hasn't expired.

### Domain Model

Entities use the **factory method pattern** — constructors are `protected`, all creation goes through static factories (`User.register()`, `Organization.register()`, etc.). All state mutations go through named methods that enforce invariants.

**User state machine:**
```
PENDING ──(changePassword)──► ACTIVE
   │                              │
   └──(softDelete)──► DELETED ◄───┘
```

PENDING users are forced through the `FIRST_LOGIN` chain to set a real password before gaining full access. DELETED is terminal.

### Registration Link Design

One link per organization (DB unique constraint). The link UUID is generated first, embedded as JWT `jti`, then persisted with that UUID as primary key. When a member registers, the filter decodes `jti` from the token and validates the link still exists and hasn't been revoked — the token and the DB record are tightly coupled by design.

---

## Design Philosophy

- **Org isolation is structural, not optional.** Services accept `orgId` as explicit parameters — `SecurityUtil.getCurrentUser()` is banned from the service layer to make isolation testable and auditable.
- **Tests are implementation, not afterthought.** Every new endpoint requires test coverage added in the same commit. JaCoCo enforces 85% minimum.
- **Factory methods over constructors.** Entities cannot be instantiated in an invalid state.
- **No setters for business logic.** All mutations go through named methods that can enforce state machine transitions.
- **Soft deletes only.** No hard deletes anywhere in the system.

---

## Known Limitations & Trade-offs

**Hard-coded configuration**
`AppConfig.baseUrl` is a `final` String (`http://localhost:8080`), not configurable via environment. Same for CORS — only `http://localhost:5173` is allowed. This works for local dev but blocks any real deployment without code changes.

**No refresh tokens**
A single access token with a fixed TTL. Users re-login on expiry. No token rotation, no revocation strategy.

**Registry integration not implemented**
The registration endpoint persists a `RegistrationRecord` with `SUCCESS` status, but the TODO comment says validation + sending to the registry is not done. The core feature of the product is a stub.

**Generic exception handling**
`IllegalArgumentException` → 400, `IllegalStateException` → 409. There's a TODO in `ApiExceptionHandler`: *"come up with domain specific exceptions"*. This leaks implementation detail and makes the exception surface harder to control.

**No pagination**
`findAll()` returns the entire list. Not a problem for early tenants; becomes a problem at scale.

**Username uniqueness is global, not per-org**
`users_username_key` is a global unique constraint. `UsernameGenerator` uses per-org uniqueness logic with a counter, but the DB-level constraint is stricter. Two different orgs cannot have a user with the same username — which is probably unintentional.

**No rate limiting or request logging**
No throttling on any endpoint. No request/response interceptor logging despite OpenTelemetry being wired in.

**No 2FA, no email**
Password reset is admin-initiated only. No self-service, no email notifications, no 2FA.

---

## What It Demonstrates Well

- Custom Spring Security filter chain architecture with multiple ordered chains
- JWT design where token type determines which chain authenticates it
- Multi-tenancy enforced structurally at the service layer
- Domain modeling with factory methods, state machines, and enforced invariants
- Integration testing with real PostgreSQL via Testcontainers
- Flyway schema migration discipline
- OpenTelemetry span tagging for distributed tracing
