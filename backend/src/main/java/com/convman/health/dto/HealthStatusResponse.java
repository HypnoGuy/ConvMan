package com.convman.health.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Service and database health status")
public record HealthStatusResponse(
        @Schema(example = "UP") String status,
        @Schema(example = "convman-backend") String service,
        @Schema(description = "Whether the database connection responded successfully") boolean databaseConnected,
        @Schema(description = "UTC timestamp of the health check") Instant timestamp) {
}
