import { zodResolver } from '@hookform/resolvers/zod';
import { useForm } from 'react-hook-form';
import {
  useCreateHealthCheckLogMutation,
  useHealthStatusQuery,
} from '@/features/health/api/healthApi';
import {
  createHealthCheckLogSchema,
  type CreateHealthCheckLogInput,
} from '@/features/health/schemas/healthSchemas';
import { ApiError } from '@/shared/api/client';

export function HealthDashboard() {
  const healthQuery = useHealthStatusQuery();
  const createLogMutation = useCreateHealthCheckLogMutation();

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<CreateHealthCheckLogInput>({
    resolver: zodResolver(createHealthCheckLogSchema),
    defaultValues: {
      source: 'web-client',
      message: '',
    },
  });

  const onSubmit = (values: CreateHealthCheckLogInput) => {
    createLogMutation.mutate(values, {
      onSuccess: () => {
        reset({ source: values.source, message: '' });
      },
    });
  };

  return (
    <div className="grid gap-6 md:grid-cols-2">
      <section className="rounded-xl border border-slate-800 bg-slate-900 p-6">
        <div className="flex items-center justify-between">
          <h2 className="text-lg font-semibold text-white">Backend Health</h2>
          <button
            type="button"
            onClick={() => void healthQuery.refetch()}
            disabled={healthQuery.isFetching}
            className="rounded-md bg-slate-800 px-3 py-1.5 text-xs font-medium text-slate-200 transition hover:bg-slate-700 disabled:opacity-50"
          >
            {healthQuery.isFetching ? 'Checking...' : 'Refresh'}
          </button>
        </div>

        <p className="mt-1 text-sm text-slate-400">
          Powered by TanStack Query calling <code className="text-slate-300">GET /api/v1/health</code>.
        </p>

        <div className="mt-5">
          {healthQuery.isPending && (
            <p className="text-sm text-slate-400">Checking backend connectivity...</p>
          )}

          {healthQuery.isError && (
            <div
              role="alert"
              className="rounded-lg border border-rose-800/70 bg-rose-950/50 p-4 text-sm text-rose-200"
            >
              <p className="font-medium">Unable to reach backend</p>
              <p className="mt-1 text-xs text-rose-300">{healthQuery.error.message}</p>
            </div>
          )}

          {healthQuery.isSuccess && (
            <dl className="space-y-3 rounded-lg border border-slate-800 bg-slate-950/60 p-4 text-sm">
              <div className="flex items-center justify-between">
                <dt className="text-slate-400">Status</dt>
                <dd className="inline-flex items-center gap-1.5 font-medium text-emerald-400">
                  <span className="h-2 w-2 rounded-full bg-emerald-400" />
                  {healthQuery.data.status}
                </dd>
              </div>
              <div className="flex items-center justify-between">
                <dt className="text-slate-400">Service</dt>
                <dd className="font-mono text-xs text-slate-200">{healthQuery.data.service}</dd>
              </div>
              <div className="flex items-center justify-between">
                <dt className="text-slate-400">Database</dt>
                <dd className="text-slate-200">
                  {healthQuery.data.databaseConnected ? 'Connected' : 'Disconnected'}
                </dd>
              </div>
              <div className="flex items-center justify-between">
                <dt className="text-slate-400">Timestamp</dt>
                <dd className="font-mono text-xs text-slate-300">{healthQuery.data.timestamp}</dd>
              </div>
            </dl>
          )}
        </div>
      </section>

      <section className="rounded-xl border border-slate-800 bg-slate-900 p-6">
        <h2 className="text-lg font-semibold text-white">Record Diagnostic Log</h2>
        <p className="mt-1 text-sm text-slate-400">
          Validated with React Hook Form + Zod. Submitting calls protected{' '}
          <code className="text-slate-300">POST /api/v1/health/logs</code>.
        </p>

        <form onSubmit={handleSubmit(onSubmit)} noValidate className="mt-5 space-y-4">
          <div>
            <label htmlFor="source" className="block text-sm font-medium text-slate-200">
              Source
            </label>
            <input
              id="source"
              type="text"
              aria-invalid={Boolean(errors.source)}
              aria-describedby={errors.source ? 'source-error' : undefined}
              {...register('source')}
              className="mt-1.5 w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white placeholder-slate-500 focus:border-brand-500 focus:outline-none"
            />
            {errors.source && (
              <p id="source-error" role="alert" className="mt-1 text-xs text-rose-400">
                {errors.source.message}
              </p>
            )}
          </div>

          <div>
            <label htmlFor="message" className="block text-sm font-medium text-slate-200">
              Message
            </label>
            <input
              id="message"
              type="text"
              placeholder="Connectivity check passed"
              aria-invalid={Boolean(errors.message)}
              aria-describedby={errors.message ? 'message-error' : undefined}
              {...register('message')}
              className="mt-1.5 w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white placeholder-slate-500 focus:border-brand-500 focus:outline-none"
            />
            {errors.message && (
              <p id="message-error" role="alert" className="mt-1 text-xs text-rose-400">
                {errors.message.message}
              </p>
            )}
          </div>

          {createLogMutation.isError && (
            <div
              role="alert"
              className="rounded-lg border border-amber-800/70 bg-amber-950/50 p-3 text-xs text-amber-200"
            >
              {createLogMutation.error instanceof ApiError && createLogMutation.error.status === 401
                ? '401 Unauthorized — endpoint is protected by Spring Security by default.'
                : createLogMutation.error.message}
            </div>
          )}

          {createLogMutation.isSuccess && (
            <p className="text-xs text-emerald-400">
              Recorded log #{createLogMutation.data.id}.
            </p>
          )}

          <button
            type="submit"
            disabled={isSubmitting || createLogMutation.isPending}
            className="w-full rounded-lg bg-brand-600 px-4 py-2 text-sm font-medium text-white transition hover:bg-brand-500 disabled:opacity-50"
          >
            {createLogMutation.isPending ? 'Submitting...' : 'Submit Log'}
          </button>
        </form>
      </section>
    </div>
  );
}
