package com.convman.convention;

import static org.assertj.core.api.Assertions.assertThat;

import com.convman.convention.dto.ConventionResponse;
import com.convman.convention.dto.CreateConventionRequest;
import com.convman.convention.dto.UpdateConventionRequest;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class ConventionMapperTest {

    private final ConventionMapper mapper = Mappers.getMapper(ConventionMapper.class);

    @Test
    void mapsCreateRequestToEntityAndEntityToResponse() {
        CreateConventionRequest request = new CreateConventionRequest(
                "CON026",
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
    void updatesExistingEntityInPlaceWithoutMutatingId() {
        Convention entity = new Convention(
                "CON026",
                LocalDate.of(2026, 8, 14),
                LocalDate.of(2026, 8, 16),
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 8, 10));

        UpdateConventionRequest updateRequest = new UpdateConventionRequest(
                "CON027",
                LocalDate.of(2027, 9, 10),
                LocalDate.of(2027, 9, 12),
                null,
                null);

        mapper.updateEntity(updateRequest, entity);

        assertThat(entity.getId()).isNull();
        assertThat(entity.getCreatedAt()).isNull();
        assertThat(entity.getUpdatedAt()).isNull();
        assertThat(entity.getVersion()).isNull();
        assertThat(entity.getCode()).isEqualTo("CON027");
        assertThat(entity.getStartDate()).isEqualTo(LocalDate.of(2027, 9, 10));
        assertThat(entity.getEndDate()).isEqualTo(LocalDate.of(2027, 9, 12));
        assertThat(entity.getTicketsOnSaleDate()).isNull();
        assertThat(entity.getTicketsOffSaleDate()).isNull();
    }
}
