# ConvMan

Commercial-grade full-stack monorepo built with **Spring Boot 3.4+ (Java 21)** and **React + TypeScript (Vite + Tailwind CSS v4)**.

## Repository Layout

```text
ConvMan/
├── backend/              # Spring Boot 3.4+, Java 21, Maven, JPA, Flyway, Security, MapStruct, OpenAPI, Testcontainers
├── frontend/             # React 19, TypeScript (strict), Vite, Tailwind CSS v4, TanStack Query, RHF, Zod
├── .agents/rules/        # Scoped AI agent coding guardrails
├── AGENTS.md             # Root monorepo agent instructions
├── docker-compose.yml    # Local MySQL 8.4 database service
└── .env.example          # Environment variable template
```

## Prerequisites

- **Java 21** (JDK 21 recommended)
- **Node.js 22+** and **npm 10+**
- **Docker** (for local MySQL 8 and Testcontainers integration tests)

## Quickstart

### 1. Environment Variables

```bash
cp .env.example .env
```

### 2. Start Local MySQL 8

```bash
docker compose up -d
```

### 3. Run the Backend

From `/backend` (using the included Maven Wrapper):

```bash
# macOS / Linux
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Windows PowerShell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

- API base URL: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Actuator Health: `http://localhost:8080/actuator/health`

### 4. Run the Frontend

From `/frontend`:

```bash
npm install
npm run dev
```

- Web app: `http://localhost:5173` (proxies `/api` requests to `http://localhost:8080`)

## Verification Commands

### Backend

```bash
cd backend
./mvnw test            # Unit + Testcontainers MySQL 8 integration tests (requires Docker)
./mvnw test-compile    # Compile main + test sources and run MapStruct annotation processing
```

### Frontend

```bash
cd frontend
npm run typecheck      # Strict TypeScript check
npm run lint           # ESLint
npm run build          # Production Vite build
```
