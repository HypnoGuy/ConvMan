package com.convman.health;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.convman.common.config.CorsProperties;
import com.convman.common.config.SecurityConfig;
import com.convman.common.exception.GlobalExceptionHandler;
import com.convman.health.dto.HealthStatusResponse;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(HealthController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
@EnableConfigurationProperties(CorsProperties.class)
class HealthControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HealthService healthService;

    @Test
    void healthEndpointIsPublic() throws Exception {
        when(healthService.checkHealth())
                .thenReturn(new HealthStatusResponse("UP", "convman-backend", true, Instant.parse("2026-01-01T00:00:00Z")));

        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.databaseConnected").value(true));
    }

    @Test
    void logsEndpointRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/health/logs"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void createLogValidatesRequestAndReturnsProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/health/logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "source": "",
                                  "message": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.errors.source").isNotEmpty())
                .andExpect(jsonPath("$.errors.message").isNotEmpty());
    }
}
