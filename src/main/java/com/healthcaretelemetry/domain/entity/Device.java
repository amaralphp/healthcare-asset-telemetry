package com.healthcaretelemetry.domain.entity;

import java.time.Instant;
import java.util.List;

public record Device(
        String id,
        String name,
        DeviceType type,
        String location,
        DeviceStatus status,
        List<Metric> metrics,
        Instant createdAt,
        Instant updatedAt) {

    public Device {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Device id must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Device name must not be blank");
        }
        if (metrics == null) {
            metrics = List.of();
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (updatedAt == null) {
            updatedAt = Instant.now();
        }
    }

    public Device withStatus(DeviceStatus newStatus) {
        return new Device(id, name, type, location, newStatus, metrics, createdAt, Instant.now());
    }

    public Device withMetric(Metric metric) {
        var newMetrics = new java.util.ArrayList<>(metrics);
        newMetrics.add(metric);
        return new Device(id, name, type, location, status, List.copyOf(newMetrics), createdAt, Instant.now());
    }

    public boolean isOnline() {
        return status instanceof DeviceStatus.Online;
    }

    public boolean isInAlert() {
        return status instanceof DeviceStatus.Alert;
    }
}
