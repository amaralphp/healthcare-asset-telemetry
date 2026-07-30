package com.healthcaretelemetry.domain.entity;

import java.time.Instant;
import java.util.List;

public record Dashboard(
        String id,
        String name,
        List<String> deviceIds,
        List<DashboardWidget> widgets,
        Instant createdAt) {

    public Dashboard {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("dashboard id must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("dashboard name must not be blank");
        }
        if (deviceIds == null) {
            deviceIds = List.of();
        }
        if (widgets == null) {
            widgets = List.of();
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
