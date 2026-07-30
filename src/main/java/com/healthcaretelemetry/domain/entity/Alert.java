package com.healthcaretelemetry.domain.entity;

import java.time.Instant;
import java.util.UUID;

public record Alert(
        UUID id,
        String deviceId,
        String ruleId,
        AlertSeverity severity,
        String message,
        double metricValue,
        double threshold,
        Instant timestamp,
        boolean acknowledged) {

    public Alert {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (deviceId == null || deviceId.isBlank()) {
            throw new IllegalArgumentException("deviceId must not be blank");
        }
        if (severity == null) {
            throw new IllegalArgumentException("severity must not be null");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("message must not be blank");
        }
        if (timestamp == null) {
            timestamp = Instant.now();
        }
    }

    public Alert acknowledge() {
        return new Alert(id, deviceId, ruleId, severity, message, metricValue, threshold, timestamp, true);
    }
}
