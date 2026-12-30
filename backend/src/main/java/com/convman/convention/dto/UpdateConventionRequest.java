package com.convman.convention.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Schema(description = "Request payload to update an existing convention")
public record UpdateConventionRequest(
        @Schema(description = "Fixed 6-character alphanumeric convention code", example = "CON026")
        @NotBlank(message = "Code is required")
        @Size(min = 6, max = 6, message = "Code must be exactly 6 characters")
        @Pattern(regexp = "^[A-Za-z0-9]{6}$", message = "Code must contain only 6 alphanumeric characters")
        String code,

        @Schema(description = "Convention start date (inclusive)", example = "2026-08-14")
        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @Schema(description = "Convention end date (inclusive)", example = "2026-08-16")
        @NotNull(message = "End date is required")
        LocalDate endDate,

        @Schema(description = "Date tickets go on sale", example = "2026-03-01", nullable = true)
        LocalDate ticketsOnSaleDate,

        @Schema(description = "Date tickets go off sale", example = "2026-08-10", nullable = true)
        LocalDate ticketsOffSaleDate,

        @Schema(description = "Expected optimistic locking version", example = "0")
        @NotNull(message = "Version is required")
        @PositiveOrZero(message = "Version must be zero or greater")
        Long version
) {

    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "End date must be on or after start date")
    public boolean isDateRangeValid() {
        if (startDate == null || endDate == null) {
            return true;
        }
        return !endDate.isBefore(startDate);
    }

    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "Tickets off-sale date must be on or after tickets on-sale date")
    public boolean isTicketSaleDateRangeValid() {
        if (ticketsOnSaleDate == null || ticketsOffSaleDate == null) {
            return true;
        }
        return !ticketsOffSaleDate.isBefore(ticketsOnSaleDate);
    }

    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "Tickets on-sale date is required when tickets off-sale date is set")
    public boolean isTicketOnSaleDateRequiredWhenOffSaleSet() {
        return ticketsOffSaleDate == null || ticketsOnSaleDate != null;
    }

    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "Ticket sale dates must be on or before convention end date")
    public boolean isTicketSaleBeforeConventionEnd() {
        if (endDate == null) {
            return true;
        }
        boolean onSaleValid = ticketsOnSaleDate == null || !ticketsOnSaleDate.isAfter(endDate);
        boolean offSaleValid = ticketsOffSaleDate == null || !ticketsOffSaleDate.isAfter(endDate);
        return onSaleValid && offSaleValid;
    }
}
