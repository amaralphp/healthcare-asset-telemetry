package com.healthcaretelemetry.application.query.usecase;

import com.healthcaretelemetry.application.query.port.input.GetActiveAlertsQuery;
import com.healthcaretelemetry.application.query.port.output.AlertQueryRepository;
import com.healthcaretelemetry.domain.entity.Alert;
import com.healthcaretelemetry.domain.entity.AlertSeverity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class GetActiveAlertsService implements GetActiveAlertsQuery {

    private final AlertQueryRepository alertRepository;

    public GetActiveAlertsService(AlertQueryRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    @Override
    public List<Alert> getAlertsByDevice(String deviceId) {
        return alertRepository.findByDeviceId(deviceId);
    }

    @Override
    public List<Alert> getAlertsBySeverity(AlertSeverity severity) {
        return alertRepository.findBySeverity(severity);
    }

    @Override
    public List<Alert> getActiveAlerts() {
        return alertRepository.findByAcknowledged(false);
    }

    @Override
    public List<Alert> getAllAlerts() {
        return alertRepository.findAll();
    }

    @Override
    public Optional<Alert> getAlertById(UUID id) {
        return alertRepository.findById(id);
    }

    @Override
    public Alert acknowledgeAlert(UUID id) {
        var alert = alertRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found: " + id));
        var acknowledged = alert.acknowledge();
        return alertRepository.save(acknowledged);
    }
}
