package com.convman.health.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Persisted health check log entry")
public record HealthCheckLogResponse(
        Long id,
        String source,
        String message,
        Instant createdAt) {
}
