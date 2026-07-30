package com.healthcaretelemetry.application.query.port.output;

import com.healthcaretelemetry.domain.entity.Alert;
import com.healthcaretelemetry.domain.entity.AlertSeverity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AlertQueryRepository {
    List<Alert> findByDeviceId(String deviceId);
    List<Alert> findBySeverity(AlertSeverity severity);
    List<Alert> findByAcknowledged(boolean acknowledged);
    Optional<Alert> findById(UUID id);
    Alert save(Alert alert);
    List<Alert> findAll();
    long countUnacknowledged();
}
