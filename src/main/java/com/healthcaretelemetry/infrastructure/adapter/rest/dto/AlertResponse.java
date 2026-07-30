package com.healthcaretelemetry.infrastructure.adapter.rest.dto;

import com.healthcaretelemetry.domain.entity.Alert;

import java.time.Instant;
import java.util.UUID;

public record AlertResponse(
        UUID id,
        String deviceId,
        String ruleId,
        String severity,
        String message,
        double metricValue,
        double threshold,
        Instant timestamp,
        boolean acknowledged) {

    public static AlertResponse fromDomain(Alert alert) {
        return new AlertResponse(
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
