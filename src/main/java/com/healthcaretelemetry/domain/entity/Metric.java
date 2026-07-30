package com.healthcaretelemetry.domain.entity;

import java.time.Instant;
import java.util.UUID;

public record Metric(
        UUID id,
        String deviceId,
        MetricType type,
        double value,
        String unit,
        Instant timestamp) {

    public Metric {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (deviceId == null || deviceId.isBlank()) {
            throw new IllegalArgumentException("deviceId must not be blank");
        }
        if (type == null) {
            throw new IllegalArgumentException("metricType must not be null");
        }
        if (unit == null || unit.isBlank()) {
            unit = type.unit();
        }
        if (timestamp == null) {
            timestamp = Instant.now();
        }
    }

    public Metric(String deviceId, MetricType type, double value) {
        this(null, deviceId, type, value, type.unit(), Instant.now());
    }

    public Metric(String deviceId, MetricType type, double value, Instant timestamp) {
        this(null, deviceId, type, value, type.unit(), timestamp);
    }
}
