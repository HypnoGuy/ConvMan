package com.convman.health;

import static org.assertj.core.api.Assertions.assertThat;

import com.convman.health.dto.CreateHealthCheckLogRequest;
import com.convman.health.dto.HealthCheckLogResponse;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class HealthCheckLogMapperTest {

    private final HealthCheckLogMapper mapper = Mappers.getMapper(HealthCheckLogMapper.class);

    @Test
    void mapsRequestToEntityAndEntityToResponse() {
        CreateHealthCheckLogRequest request = new CreateHealthCheckLogRequest("ci-smoke", "All systems nominal");

        HealthCheckLog entity = mapper.toEntity(request);
        assertThat(entity.getId()).isNull();
        assertThat(entity.getCreatedAt()).isNull();
        assertThat(entity.getSource()).isEqualTo("ci-smoke");
        assertThat(entity.getMessage()).isEqualTo("All systems nominal");

        HealthCheckLogResponse response = mapper.toResponse(entity);
        assertThat(response.source()).isEqualTo("ci-smoke");
        assertThat(response.message()).isEqualTo("All systems nominal");
    }
}
