# ConvMan — Monorepo Agent Instructions

This repository is a commercial-grade full-stack monorepo. Every change must adhere to the architecture, security, typing, and testing standards below, as well as the scoped rule files in `.agents/rules/`.

## Scoped Rules

Always read and enforce the relevant rule file before editing code in its subtree:
- Backend (`/backend`): [.agents/rules/backend-spring.md](.agents/rules/backend-spring.md)
- Frontend (`/frontend`): [.agents/rules/frontend-react.md](.agents/rules/frontend-react.md)

## Monorepo Architecture

| Path | Stack | Structure |
| :--- | :--- | :--- |
| `/backend` | Spring Boot 3.4+, Java 21, Maven, Spring Web, Spring Data JPA, Spring Security, Flyway, MySQL 8, MapStruct, SpringDoc OpenAPI, Testcontainers | Package-by-feature under `com.convman.<feature>` + shared `com.convman.common` |
| `/frontend` | React 19, TypeScript (strict), Vite, Tailwind CSS v4, TanStack Query, React Hook Form, Zod | Feature-based under `src/features/<feature>` + `src/shared` + `src/app` |
| `/` | Docker Compose (MySQL 8.4), `.env.example`, `.gitignore` | Shared infrastructure & guardrails |

## Cross-Cutting Rules

1. **API Contract Discipline**:
   - Version all REST endpoints under `/api/v1/...`.
   - Use RFC 7807 `ProblemDetail` (`application/problem+json`) for error responses across backend and frontend.
   - Keep backend Java Record DTOs, OpenAPI schemas, and frontend Zod schemas in sync whenever an endpoint changes.
2. **Secrets & Environment Hygiene**:
   - Never commit `.env`, credentials, API keys, or private keys.
   - Any newly introduced environment variable must be documented in `.env.example` with a safe placeholder/default.
   - Never expose secrets via `VITE_*` variables (they are bundled into client JavaScript).
3. **Database Safety**:
   - All schema changes must be delivered as immutable, versioned Flyway migrations under `backend/src/main/resources/db/migration/` (`V<n>__<description>.sql`).
   - Never enable Hibernate `ddl-auto: update` or `create`. Keep `ddl-auto: validate`.
4. **Verification Before Completion**:
   - Backend changes: run `./mvnw test-compile` (and `./mvnw test` when Docker is available).
   - Frontend changes: run `npm run typecheck`, `npm run lint`, and `npm run build`.
   - Infrastructure changes: validate `docker compose config`.
