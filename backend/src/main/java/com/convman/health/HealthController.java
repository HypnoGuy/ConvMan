package com.convman.health;

import com.convman.common.config.OpenApiConfig;
import com.convman.health.dto.CreateHealthCheckLogRequest;
import com.convman.health.dto.HealthCheckLogResponse;
import com.convman.health.dto.HealthStatusResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "Health", description = "Service health and connectivity diagnostics")
public class HealthController {

    private final HealthService healthService;

    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping
    @Operation(summary = "Get service health status")
    @ApiResponse(responseCode = "200", description = "Service and database are healthy")
    public HealthStatusResponse getHealth() {
        return healthService.checkHealth();
    }

    @GetMapping("/logs")
    @SecurityRequirement(name = OpenApiConfig.BEARER_SCHEME_NAME)
    @Operation(summary = "List recent health check logs")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Recent health check logs returned"),
        @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public List<HealthCheckLogResponse> getRecentLogs() {
        return healthService.getRecentLogs();
    }

    @PostMapping("/logs")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = OpenApiConfig.BEARER_SCHEME_NAME)
    @Operation(summary = "Record a new health check log entry")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Health check log recorded"),
        @ApiResponse(responseCode = "400", description = "Validation error"),
        @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public HealthCheckLogResponse createLog(@Valid @RequestBody CreateHealthCheckLogRequest request) {
        return healthService.recordLog(request);
    }
}
