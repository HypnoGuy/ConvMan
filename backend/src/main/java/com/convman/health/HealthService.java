package com.convman.health;

import com.convman.health.dto.CreateHealthCheckLogRequest;
import com.convman.health.dto.HealthCheckLogResponse;
import com.convman.health.dto.HealthStatusResponse;
import java.time.Instant;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HealthService {

    private final HealthCheckLogRepository repository;
    private final HealthCheckLogMapper mapper;
    private final String applicationName;

    public HealthService(
            HealthCheckLogRepository repository,
            HealthCheckLogMapper mapper,
            @Value("${spring.application.name:convman-backend}") String applicationName) {
        this.repository = repository;
        this.mapper = mapper;
        this.applicationName = applicationName;
    }

    @Transactional(readOnly = true)
    public HealthStatusResponse checkHealth() {
        repository.count();
        return new HealthStatusResponse("UP", applicationName, true, Instant.now());
    }

    @Transactional(readOnly = true)
    public List<HealthCheckLogResponse> getRecentLogs() {
        return repository.findTop20ByOrderByCreatedAtDesc().stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional
    public HealthCheckLogResponse recordLog(CreateHealthCheckLogRequest request) {
        HealthCheckLog entity = mapper.toEntity(request);
        HealthCheckLog saved = repository.save(entity);
        return mapper.toResponse(saved);
    }
}
