package com.healthcaretelemetry.infrastructure.adapter.kafka;

import java.time.Instant;
import java.util.UUID;

public record EnrichedMetricEvent(
        UUID id,
        String deviceId,
        String metricType,
        double value,
        String unit,
        Instant timestamp,
        double movingAverage,
        double standardDeviation,
        long sampleCount) {
}
