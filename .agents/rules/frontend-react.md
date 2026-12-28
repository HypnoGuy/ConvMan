---
description: Frontend React + TypeScript (strict) + Vite + Tailwind CSS v4 + TanStack Query + React Hook Form + Zod conventions for /frontend.
---

# Frontend Rules — React, TypeScript & Vite (`/frontend`)

These rules apply to all code under `frontend/`.

## 1. Architecture & Directory Structure

- Organize code by feature under `src/features/<feature>/`:
  - `api/` — typed API calls, Zod response schemas, and TanStack Query hooks + query key factory
  - `components/` — feature-specific UI components and forms
  - `schemas/` — Zod validation schemas for forms and domain inputs
  - `types.ts` — feature-specific TypeScript types (prefer `z.infer<typeof schema>`)
- Place app shell, routing, and global providers in `src/app/`.
- Place reusable, domain-agnostic primitives in `src/shared/` (`api/`, `components/`, `lib/`, `types/`).
- Use the `@/` path alias for cross-folder imports; avoid deep relative chains like `../../../`.
- Features must not reach into another feature's internal files; import only from its public entry point or lift shared code to `src/shared/`.

## 2. TypeScript (Strict Mode)

- Keep strict compiler flags enabled (`strict`, `noUncheckedIndexedAccess`, `noUnusedLocals`, `noUnusedParameters`).
- **Never use `any`.** Use `unknown` at untrusted boundaries and narrow with Zod or type guards.
- Avoid non-null assertions (`!`) and unsafe `as` type casts—validate external data (API responses, env vars, URL params) with **Zod**.
- Derive TypeScript types from Zod schemas via `z.infer<typeof ...>` to keep runtime validation and static types in sync.

## 3. Server State (TanStack Query)

- Manage **all server state with TanStack Query** (`useQuery`, `useMutation`).
- **Never fetch API data inside `useEffect` + `useState`.**
- Define a centralized query key factory per feature (e.g., `healthKeys.all`, `healthKeys.status()`).
- Invalidate relevant query keys inside mutation `onSuccess` handlers.
- Route all HTTP calls through `src/shared/api/client.ts` so base URLs, headers, and RFC 7807 `ProblemDetail` error parsing are consistent.
- Always render explicit **loading**, **error**, and **empty** UI states.

## 4. Forms & Validation (React Hook Form + Zod)

- Build **all forms with `react-hook-form` + `@hookform/resolvers/zod` + `zod`**.
- Define the Zod schema first, infer the form values type with `z.infer`, and pass `zodResolver(schema)` to `useForm`.
- Display accessible inline field errors (`aria-invalid`, `aria-describedby`, `role="alert"`) and disable submit buttons while `isSubmitting` / mutation `isPending`.
- Map backend validation `ProblemDetail` errors cleanly to form or banner error state.

## 5. Styling & Accessibility (Tailwind CSS v4)

- Style components using **Tailwind CSS utility classes**; avoid ad-hoc inline `style={{ ... }}` and global CSS overrides.
- Define design tokens/theme extensions in `src/index.css` via Tailwind v4 `@theme`.
- Use semantic HTML (`<main>`, `<header>`, `<section>`, `<button type="button|submit">`, `<label htmlFor="...">`) and keyboard-accessible controls.

## 6. Quality Gates

Before completing any frontend task, ensure all three commands pass cleanly:
- `npm run typecheck`
- `npm run lint`
- `npm run build`
