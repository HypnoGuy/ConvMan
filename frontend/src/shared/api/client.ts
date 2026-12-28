import { z } from 'zod';
import { env } from '@/shared/lib/env';

const problemDetailSchema = z.object({
  type: z.string().optional(),
  title: z.string().optional(),
  status: z.number().optional(),
  detail: z.string().optional(),
  errors: z.record(z.string()).optional(),
});

export type ProblemDetail = z.infer<typeof problemDetailSchema>;

export class ApiError extends Error {
  readonly status: number;
  readonly problem?: ProblemDetail;

  constructor(message: string, status: number, problem?: ProblemDetail) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.problem = problem;
  }
}

export async function apiRequest<T>(
  path: string,
  schema: z.ZodType<T>,
  init?: RequestInit,
): Promise<T> {
  const url = `${env.VITE_API_BASE_URL}${path}`;
  const response = await fetch(url, {
    ...init,
    headers: {
      Accept: 'application/json',
      'Content-Type': 'application/json',
      ...init?.headers,
    },
  });

  if (!response.ok) {
    let problem: ProblemDetail | undefined;
    try {
      const parsed = problemDetailSchema.safeParse(await response.json());
      if (parsed.success) {
        problem = parsed.data;
      }
    } catch {
      // Response body was empty or not JSON
    }

    const message =
      problem?.detail ?? problem?.title ?? `Request failed with status ${response.status}`;
    throw new ApiError(message, response.status, problem);
  }

  const raw: unknown = await response.json();
  return schema.parse(raw);
}
