package com.convman.convention;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.convman.TestcontainersConfiguration;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class ConventionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void fullCrudLifecyclePersistsAgainstMysqlConventionTable() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/v1/conventions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "con026",
                                  "startDate": "2026-08-14",
                                  "endDate": "2026-08-16",
                                  "ticketsOnSaleDate": "2026-03-01",
                                  "ticketsOffSaleDate": "2026-08-10"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.code").value("CON026"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty())
                .andExpect(jsonPath("$.version").value(0))
                .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long id = created.get("id").asLong();

        mockMvc.perform(get("/api/v1/conventions/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("CON026"))
                .andExpect(jsonPath("$.startDate").value("2026-08-14"));

        mockMvc.perform(get("/api/v1/conventions/code/con026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        mockMvc.perform(put("/api/v1/conventions/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "CON027",
                                  "startDate": "2027-08-13",
                                  "endDate": "2027-08-15",
                                  "ticketsOnSaleDate": null,
                                  "ticketsOffSaleDate": null,
                                  "version": 0
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("CON027"))
                .andExpect(jsonPath("$.ticketsOnSaleDate").isEmpty())
                .andExpect(jsonPath("$.version").value(1));

        mockMvc.perform(put("/api/v1/conventions/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "CON028",
                                  "startDate": "2028-08-13",
                                  "endDate": "2028-08-15",
                                  "ticketsOnSaleDate": null,
                                  "ticketsOffSaleDate": null,
                                  "version": 0
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Resource Conflict"));

        mockMvc.perform(delete("/api/v1/conventions/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/conventions/{id}", id))
                .andExpect(status().isNotFound());
    }
}
