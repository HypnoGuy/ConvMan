package com.convman.convention;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.convman.common.config.CorsProperties;
import com.convman.common.config.SecurityConfig;
import com.convman.common.exception.GlobalExceptionHandler;
import com.convman.common.exception.ResourceConflictException;
import com.convman.common.exception.ResourceNotFoundException;
import com.convman.convention.dto.ConventionResponse;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ConventionController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
@EnableConfigurationProperties(CorsProperties.class)
class ConventionControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConventionService conventionService;

    @Test
    void listConventionsRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/conventions"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void createConventionReturnsCreatedWithLocationHeader() throws Exception {
        when(conventionService.createConvention(any()))
                .thenReturn(new ConventionResponse(
                        42L,
                        "CON026",
                        LocalDate.of(2026, 8, 14),
                        LocalDate.of(2026, 8, 16),
                        LocalDate.of(2026, 3, 1),
                        LocalDate.of(2026, 8, 10),
                        Instant.parse("2026-01-15T10:30:00Z"),
                        Instant.parse("2026-01-15T10:30:00Z"),
                        0L));

        mockMvc.perform(post("/api/v1/conventions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "CON026",
                                  "startDate": "2026-08-14",
                                  "endDate": "2026-08-16",
                                  "ticketsOnSaleDate": "2026-03-01",
                                  "ticketsOffSaleDate": "2026-08-10"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/conventions/42"))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.code").value("CON026"));
    }

    @Test
    @WithMockUser
    void createConventionValidatesCodeAndDateRangesWithProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/conventions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "BAD",
                                  "startDate": "2026-08-16",
                                  "endDate": "2026-08-14",
                                  "ticketsOnSaleDate": "2026-08-10",
                                  "ticketsOffSaleDate": "2026-03-01"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.errors.code").isNotEmpty())
                .andExpect(jsonPath("$.errors.dateRangeValid").isNotEmpty())
                .andExpect(jsonPath("$.errors.ticketSaleDateRangeValid").isNotEmpty());
    }

    @Test
    @WithMockUser
    void createConventionReturnsConflictProblemDetailWhenCodeExists() throws Exception {
        when(conventionService.createConvention(any()))
                .thenThrow(new ResourceConflictException("Convention already exists with code: CON026"));

        mockMvc.perform(post("/api/v1/conventions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "CON026",
                                  "startDate": "2026-08-14",
                                  "endDate": "2026-08-16"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Resource Conflict"));
    }

    @Test
    @WithMockUser
    void getConventionByIdReturnsNotFoundProblemDetailWhenMissing() throws Exception {
        when(conventionService.getConventionById(99L))
                .thenThrow(new ResourceNotFoundException("Convention not found with id: 99"));

        mockMvc.perform(get("/api/v1/conventions/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @WithMockUser
    void deleteConventionReturnsNoContent() throws Exception {
        doNothing().when(conventionService).deleteConvention(42L);

        mockMvc.perform(delete("/api/v1/conventions/42"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void createConventionRejectsTicketSaleWindowAfterEndDateOrMissingOnSaleDate() throws Exception {
        mockMvc.perform(post("/api/v1/conventions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "CON026",
                                  "startDate": "2026-08-14",
                                  "endDate": "2026-08-16",
                                  "ticketsOnSaleDate": null,
                                  "ticketsOffSaleDate": "2026-08-20"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.errors.ticketOnSaleDateRequiredWhenOffSaleSet").isNotEmpty())
                .andExpect(jsonPath("$.errors.ticketSaleBeforeConventionEnd").isNotEmpty());
    }

    @Test
    @WithMockUser
    void updateConventionRequiresVersionAndMapsOptimisticLockConflict() throws Exception {
        mockMvc.perform(put("/api/v1/conventions/42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "CON026",
                                  "startDate": "2026-08-14",
                                  "endDate": "2026-08-16"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.version").isNotEmpty());

        when(conventionService.updateConvention(any(), any()))
                .thenThrow(new ObjectOptimisticLockingFailureException(Convention.class, 42L));

        mockMvc.perform(put("/api/v1/conventions/42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "CON026",
                                  "startDate": "2026-08-14",
                                  "endDate": "2026-08-16",
                                  "version": 0
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Resource Conflict"));
    }
}
