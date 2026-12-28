package com.convman.health.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Payload to record a health check log entry")
public record CreateHealthCheckLogRequest(
        @Schema(example = "web-client")
        @NotBlank(message = "Source is required")
        @Size(max = 64, message = "Source must be at most 64 characters")
        String source,

        @Schema(example = "Manual connectivity check passed")
        @NotBlank(message = "Message is required")
        @Size(max = 255, message = "Message must be at most 255 characters")
        String message) {
}
