import { z } from 'zod';

export const healthStatusSchema = z.object({
  status: z.string(),
  service: z.string(),
  databaseConnected: z.boolean(),
  timestamp: z.string(),
});

export type HealthStatus = z.infer<typeof healthStatusSchema>;

export const healthCheckLogSchema = z.object({
  id: z.number(),
  source: z.string(),
  message: z.string(),
  createdAt: z.string(),
});

export type HealthCheckLog = z.infer<typeof healthCheckLogSchema>;

export const createHealthCheckLogSchema = z.object({
  source: z
    .string()
    .trim()
    .min(1, 'Source is required')
    .max(64, 'Source must be at most 64 characters'),
  message: z
    .string()
    .trim()
    .min(1, 'Message is required')
    .max(255, 'Message must be at most 255 characters'),
});

export type CreateHealthCheckLogInput = z.infer<typeof createHealthCheckLogSchema>;
