import { HealthDashboard } from '@/features/health/components/HealthDashboard';

export function App() {
  return (
    <div className="min-h-screen bg-slate-950 text-slate-100">
      <header className="border-b border-slate-800 bg-slate-900/70 backdrop-blur">
        <div className="mx-auto flex max-w-4xl items-center justify-between px-6 py-4">
          <div className="flex items-center gap-3">
            <span className="inline-flex h-8 w-8 items-center justify-center rounded-lg bg-brand-600 text-sm font-bold text-white">
              CM
            </span>
            <div>
              <h1 className="text-base font-semibold tracking-tight text-white">ConvMan</h1>
              <p className="text-xs text-slate-400">Spring Boot 3.4 + React TypeScript Monorepo</p>
            </div>
          </div>
          <a
            href="http://localhost:8080/swagger-ui.html"
            target="_blank"
            rel="noreferrer"
            className="rounded-md border border-slate-700 px-3 py-1.5 text-xs font-medium text-slate-200 transition hover:border-slate-500 hover:text-white"
          >
            OpenAPI Docs
          </a>
        </div>
      </header>

      <main className="mx-auto max-w-4xl px-6 py-10">
        <HealthDashboard />
      </main>
    </div>
  );
}
