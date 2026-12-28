package com.convman.health;

import com.convman.health.dto.CreateHealthCheckLogRequest;
import com.convman.health.dto.HealthCheckLogResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface HealthCheckLogMapper {

    HealthCheckLogResponse toResponse(HealthCheckLog entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    HealthCheckLog toEntity(CreateHealthCheckLogRequest request);
}
