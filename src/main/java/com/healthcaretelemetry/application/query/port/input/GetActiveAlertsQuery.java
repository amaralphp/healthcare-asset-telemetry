package com.healthcaretelemetry.application.query.port.input;

import com.healthcaretelemetry.domain.entity.Alert;
import com.healthcaretelemetry.domain.entity.AlertSeverity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetActiveAlertsQuery {
    List<Alert> getAlertsByDevice(String deviceId);
    List<Alert> getAlertsBySeverity(AlertSeverity severity);
    List<Alert> getActiveAlerts();
    List<Alert> getAllAlerts();
    Optional<Alert> getAlertById(UUID id);
    Alert acknowledgeAlert(UUID id);
}
