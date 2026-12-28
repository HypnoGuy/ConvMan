---
description: Backend Spring Boot 3.4+ (Java 21, Maven, JPA, Flyway, Security, MapStruct, OpenAPI, Testcontainers) conventions for /backend.
---

# Backend Rules — Spring Boot 3.4+ & Java 21 (`/backend`)

These rules apply to all code under `backend/`.

## 1. Architecture & Package-by-Feature

- Base package: `com.convman`.
- Organize domain code **strictly by feature** (`com.convman.<feature>`), not by global technical layers (`controllers/`, `services/`, `repositories/`).
- Each feature package owns its vertical slice:
  - `*Controller` (HTTP transport only; no business logic or direct repository calls)
  - `*Service` (transactional boundaries and business logic)
  - `*Repository` (Spring Data JPA repositories)
  - `*` JPA entities
  - `*Mapper` (MapStruct interfaces)
  - `dto/` subpackage for request/response Java Records
- Keep feature internals package-private wherever possible; expose only the service/DTOs needed by other features.
- Place cross-cutting infrastructure only in `com.convman.common` (`config/`, `exception/`, shared web utilities).

## 2. Java 21 & DTOs

- Target **Java 21** idioms (records, pattern matching, sealed types, switch expressions, `var` only when the type is obvious).
- **All API request and response DTOs MUST be Java `record` types.**
- **Never expose JPA `@Entity` classes directly** from controllers or accept them as `@RequestBody` parameters.
- Validate all incoming DTOs with Jakarta Bean Validation (`@Valid`, `@NotBlank`, `@Size`, `@Email`, etc.).
- Use **constructor injection exclusively** (never `@Autowired` field injection).

## 3. Mapping (MapStruct)

- Use **MapStruct** (`@Mapper`) for Entity <-> Record DTO conversions.
- Rely on the compiler defaults configured in `pom.xml`:
  - `componentModel = "spring"`
  - `unmappedTargetPolicy = ReportingPolicy.ERROR`
- Explicitly `@Mapping(target = "...", ignore = true)` for database-managed fields (e.g., `id`, `createdAt`, `updatedAt`) rather than silencing unmapped target checks globally.
- Avoid manual field-by-field mapping boilerplate in services or controllers.

## 4. Persistence, JPA & Flyway

- Keep `spring.jpa.hibernate.ddl-auto=validate` and `spring.jpa.open-in-view=false`.
- Every schema change MUST be a new versioned Flyway migration in `src/main/resources/db/migration/V<version>__<snake_case_description>.sql`.
- **Never edit an already-applied Flyway migration**; add a new forward migration instead.
- Annotate read-only service methods with `@Transactional(readOnly = true)` and mutating service methods with `@Transactional`.
- Always use `FetchType.LAZY` on `@ManyToOne` / `@OneToOne` associations and avoid N+1 queries (use `@EntityGraph` or `JOIN FETCH` where appropriate).
- Use `Instant` (UTC) for timestamps and `BIGINT` / `VARCHAR` / `TIMESTAMP` types compatible with MySQL 8 (`utf8mb4`).

## 5. REST API, Error Handling & OpenAPI

- Version endpoints under `/api/v1/<plural-resource>`.
- Return proper HTTP status codes (`200`, `201 Created` with `Location` header where applicable, `204 No Content`, `400`, `401`, `403`, `404`, `409`).
- Let `GlobalExceptionHandler` translate domain and validation errors into RFC 7807 `ProblemDetail` responses—do not craft ad-hoc error maps in controllers.
- Document every controller and endpoint with SpringDoc OpenAPI annotations (`@Tag`, `@Operation`, `@ApiResponses`) so `/v3/api-docs` and `/swagger-ui.html` remain accurate.

## 6. Spring Security

- Keep REST APIs stateless (`SessionCreationPolicy.STATELESS`).
- Follow deny-by-default (`anyRequest().authenticated()`). Only explicitly allowlisted endpoints (e.g., `/actuator/health`, `/api/v1/health`, `/v3/api-docs/**`, `/swagger-ui/**`, auth login/register endpoints) may be `permitAll()`.
- Externalize CORS origins via configuration properties (`app.cors.allowed-origins` / `CORS_ALLOWED_ORIGINS`); never hardcode wildcard `*` with credentials.
- Never log secrets, passwords, tokens, or PII.

## 7. Testing

- Use **Testcontainers with MySQL 8** (`@ServiceConnection` via `TestcontainersConfiguration`) for repository and full-stack integration tests.
- **Do not use H2** as a MySQL substitute—tests must validate real MySQL 8 SQL and Flyway migrations.
- Use fast unit tests (JUnit 5 + Mockito / AssertJ) for pure domain logic and slice/integration tests (`MockMvc`) for HTTP, validation, and security behavior.
