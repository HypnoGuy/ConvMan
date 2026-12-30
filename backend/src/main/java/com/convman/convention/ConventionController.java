package com.convman.convention;

import com.convman.common.config.OpenApiConfig;
import com.convman.convention.dto.ConventionResponse;
import com.convman.convention.dto.CreateConventionRequest;
import com.convman.convention.dto.UpdateConventionRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/conventions")
@Tag(name = "Conventions", description = "Manage conventions and ticket sale windows")
@SecurityRequirement(name = OpenApiConfig.BEARER_SCHEME_NAME)
class ConventionController {

    private final ConventionService conventionService;

    ConventionController(ConventionService conventionService) {
        this.conventionService = conventionService;
    }

    @GetMapping
    @Operation(summary = "List conventions", description = "Returns all conventions ordered by start date ascending.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Conventions retrieved"),
        @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content)
    })
    List<ConventionResponse> listConventions() {
        return conventionService.listConventions();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get convention by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Convention found"),
        @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
        @ApiResponse(
                responseCode = "404",
                description = "Convention not found",
                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ConventionResponse getConventionById(
            @Parameter(description = "Convention identifier", example = "1")
            @PathVariable Long id
    ) {
        return conventionService.getConventionById(id);
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Get convention by code")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Convention found"),
        @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
        @ApiResponse(
                responseCode = "404",
                description = "Convention not found",
                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ConventionResponse getConventionByCode(
            @Parameter(description = "6-character convention code", example = "CON026")
            @PathVariable String code
    ) {
        return conventionService.getConventionByCode(code);
    }

    @PostMapping
    @Operation(summary = "Create convention")
    @ApiResponses({
        @ApiResponse(
                responseCode = "201",
                description = "Convention created",
                headers = @Header(name = "Location", description = "URI of the created convention")),
        @ApiResponse(
                responseCode = "400",
                description = "Validation error",
                content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
        @ApiResponse(
                responseCode = "409",
                description = "Convention code already exists",
                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<ConventionResponse> createConvention(@Valid @RequestBody CreateConventionRequest request) {
        ConventionResponse created = conventionService.createConvention(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update convention")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Convention updated"),
        @ApiResponse(
                responseCode = "400",
                description = "Validation error",
                content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
        @ApiResponse(
                responseCode = "404",
                description = "Convention not found",
                content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(
                responseCode = "409",
                description = "Convention code already exists or optimistic locking version conflict",
                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ConventionResponse updateConvention(
            @Parameter(description = "Convention identifier", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody UpdateConventionRequest request
    ) {
        return conventionService.updateConvention(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete convention")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Convention deleted"),
        @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
        @ApiResponse(
                responseCode = "404",
                description = "Convention not found",
                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<Void> deleteConvention(
            @Parameter(description = "Convention identifier", example = "1")
            @PathVariable Long id
    ) {
        conventionService.deleteConvention(id);
        return ResponseEntity.noContent().build();
    }
}
