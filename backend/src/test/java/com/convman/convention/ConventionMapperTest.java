package com.convman.convention;

import static org.assertj.core.api.Assertions.assertThat;

import com.convman.convention.dto.ConventionResponse;
import com.convman.convention.dto.CreateConventionRequest;
import com.convman.convention.dto.UpdateConventionRequest;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

class ConventionMapperTest {

    private final ConventionMapper mapper = Mappers.getMapper(ConventionMapper.class);

    @Test
    void mapsCreateRequestToEntityWithNormalizedCodeAndEntityToResponse() {
        CreateConventionRequest request = new CreateConventionRequest(
                "con026",
                LocalDate.of(2026, 8, 14),
                LocalDate.of(2026, 8, 16),
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 8, 10));

        Convention entity = mapper.toEntity(request);
        assertThat(entity.getId()).isNull();
        assertThat(entity.getCreatedAt()).isNull();
        assertThat(entity.getUpdatedAt()).isNull();
        assertThat(entity.getVersion()).isNull();
        assertThat(entity.getCode()).isEqualTo("CON026");
        assertThat(entity.getStartDate()).isEqualTo(LocalDate.of(2026, 8, 14));
        assertThat(entity.getEndDate()).isEqualTo(LocalDate.of(2026, 8, 16));
        assertThat(entity.getTicketsOnSaleDate()).isEqualTo(LocalDate.of(2026, 3, 1));
        assertThat(entity.getTicketsOffSaleDate()).isEqualTo(LocalDate.of(2026, 8, 10));

        ConventionResponse response = mapper.toResponse(entity);
        assertThat(response.code()).isEqualTo("CON026");
        assertThat(response.startDate()).isEqualTo(LocalDate.of(2026, 8, 14));
        assertThat(response.endDate()).isEqualTo(LocalDate.of(2026, 8, 16));
        assertThat(response.ticketsOnSaleDate()).isEqualTo(LocalDate.of(2026, 3, 1));
        assertThat(response.ticketsOffSaleDate()).isEqualTo(LocalDate.of(2026, 8, 10));
    }

    @Test
    void updatesExistingEntityInPlaceWithoutMutatingIdOrVersion() {
        Convention entity = new Convention(
                "CON026",
                LocalDate.of(2026, 8, 14),
                LocalDate.of(2026, 8, 16),
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 8, 10));
        ReflectionTestUtils.setField(entity, "id", 7L);
        ReflectionTestUtils.setField(entity, "version", 2L);

        UpdateConventionRequest updateRequest = new UpdateConventionRequest(
                "con027",
                LocalDate.of(2027, 9, 10),
                LocalDate.of(2027, 9, 12),
                null,
                null,
                2L);

        mapper.updateEntity(updateRequest, entity);

        assertThat(entity.getId()).isEqualTo(7L);
        assertThat(entity.getCreatedAt()).isNull();
        assertThat(entity.getUpdatedAt()).isNull();
        assertThat(entity.getVersion()).isEqualTo(2L);
        assertThat(entity.getCode()).isEqualTo("CON027");
        assertThat(entity.getStartDate()).isEqualTo(LocalDate.of(2027, 9, 10));
        assertThat(entity.getEndDate()).isEqualTo(LocalDate.of(2027, 9, 12));
        assertThat(entity.getTicketsOnSaleDate()).isNull();
        assertThat(entity.getTicketsOffSaleDate()).isNull();
    }

    @Test
    void entityEqualsHashCodeAndToStringFollowJpaIdentityRules() {
        Convention transientA = new Convention(
                "con026",
                LocalDate.of(2026, 8, 14),
                LocalDate.of(2026, 8, 16),
                null,
                null);
        Convention transientB = new Convention(
                "con026",
                LocalDate.of(2026, 8, 14),
                LocalDate.of(2026, 8, 16),
                null,
                null);

        assertThat(transientA).isNotEqualTo(transientB);
        assertThat(transientA.hashCode()).isEqualTo(transientB.hashCode());

        ReflectionTestUtils.setField(transientA, "id", 10L);
        ReflectionTestUtils.setField(transientB, "id", 10L);

        assertThat(transientA).isEqualTo(transientB);
        assertThat(transientA.toString()).contains("id=10", "code=CON026");
    }
}
