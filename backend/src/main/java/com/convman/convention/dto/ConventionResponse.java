package com.convman.convention.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "Convention details")
public record ConventionResponse(
        @Schema(description = "Unique convention identifier", example = "1")
        Long id,
        @Schema(description = "Fixed 6-character convention code", example = "CON026")
        String code,
        @Schema(description = "Convention start date (inclusive)", example = "2026-08-14")
        LocalDate startDate,
        @Schema(description = "Convention end date (inclusive)", example = "2026-08-16")
        LocalDate endDate,
        @Schema(description = "Date tickets go on sale", example = "2026-03-01", nullable = true)
        LocalDate ticketsOnSaleDate,
        @Schema(description = "Date tickets go off sale", example = "2026-08-10", nullable = true)
        LocalDate ticketsOffSaleDate,
        @Schema(description = "UTC timestamp when the convention was created", example = "2026-01-15T10:30:00Z")
        Instant createdAt,
        @Schema(description = "UTC timestamp when the convention was last updated", example = "2026-01-15T10:30:00Z")
        Instant updatedAt,
        @Schema(description = "Optimistic locking version", example = "0")
        Long version
) {
}
