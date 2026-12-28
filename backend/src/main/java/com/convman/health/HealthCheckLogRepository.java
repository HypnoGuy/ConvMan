package com.convman.health;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HealthCheckLogRepository extends JpaRepository<HealthCheckLog, Long> {

    List<HealthCheckLog> findTop20ByOrderByCreatedAtDesc();
}
