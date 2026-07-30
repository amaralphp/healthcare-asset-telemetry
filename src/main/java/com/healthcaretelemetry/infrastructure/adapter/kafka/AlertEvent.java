package com.healthcaretelemetry.infrastructure.adapter.kafka;

import com.healthcaretelemetry.domain.entity.Alert;
import com.healthcaretelemetry.domain.entity.AlertSeverity;

import java.time.Instant;
import java.util.UUID;

public record AlertEvent(
        UUID id,
        String deviceId,
        String ruleId,
        String severity,
        String message,
        double metricValue,
        double threshold,
        Instant timestamp,
        boolean acknowledged) {

    public Alert toDomain() {
        return new Alert(id, deviceId, ruleId, AlertSeverity.valueOf(severity), message, metricValue, threshold, timestamp, acknowledged);
    }

    public static AlertEvent fromDomain(Alert alert) {
        return new AlertEvent(
                alert.id(),
                alert.deviceId(),
                alert.ruleId(),
                alert.severity().name(),
                alert.message(),
                alert.metricValue(),
                alert.threshold(),
                alert.timestamp(),
                alert.acknowledged());
    }
}
