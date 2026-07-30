package com.healthcaretelemetry.infrastructure.adapter.kafka;

import com.healthcaretelemetry.domain.entity.Metric;
import com.healthcaretelemetry.domain.entity.MetricType;

import java.time.Instant;
import java.util.UUID;

public record MetricEvent(
        UUID id,
        String deviceId,
        String metricType,
        double value,
        String unit,
        Instant timestamp) {

    public Metric toDomain() {
        return new Metric(id, deviceId, MetricType.valueOf(metricType), value, unit, timestamp);
    }

    public static MetricEvent fromDomain(Metric metric) {
        return new MetricEvent(
                metric.id(),
                metric.deviceId(),
                metric.type().name(),
                metric.value(),
                metric.unit(),
                metric.timestamp());
    }
}
