package com.healthcaretelemetry.infrastructure.adapter.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record MetricRequest(
        @NotBlank String deviceId,
        @NotBlank String metricType,
        @Positive double value,
        String timestamp) {

    public MetricRequest {
        if (timestamp == null || timestamp.isBlank()) {
            timestamp = java.time.Instant.now().toString();
        }
    }
}
