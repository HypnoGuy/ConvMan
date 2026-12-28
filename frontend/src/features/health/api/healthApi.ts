import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiRequest } from '@/shared/api/client';
import {
  healthCheckLogSchema,
  healthStatusSchema,
  type CreateHealthCheckLogInput,
} from '@/features/health/schemas/healthSchemas';

export const healthKeys = {
  all: ['health'] as const,
  status: () => [...healthKeys.all, 'status'] as const,
  logs: () => [...healthKeys.all, 'logs'] as const,
};

export function useHealthStatusQuery() {
  return useQuery({
    queryKey: healthKeys.status(),
    queryFn: () => apiRequest('/api/v1/health', healthStatusSchema),
  });
}

export function useCreateHealthCheckLogMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (payload: CreateHealthCheckLogInput) =>
      apiRequest('/api/v1/health/logs', healthCheckLogSchema, {
        method: 'POST',
        body: JSON.stringify(payload),
      }),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: healthKeys.logs() });
    },
  });
}
