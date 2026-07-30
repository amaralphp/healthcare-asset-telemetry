package com.healthcaretelemetry.infrastructure.adapter.kafka;

import com.healthcaretelemetry.domain.entity.Aggregation;
import com.healthcaretelemetry.domain.entity.MetricType;
import com.healthcaretelemetry.domain.service.MetricAggregator;

import java.time.Duration;
import java.time.Instant;

public record AggregatedMetricEvent(
        String deviceId,
        String metricType,
        String aggregation,
        double value,
        long sampleCount,
        long windowMillis,
        Instant computedAt) {

    public static AggregatedMetricEvent fromAggregatedResult(String deviceId, MetricAggregator.AggregatedResult result) {
        return new AggregatedMetricEvent(
                deviceId,
                result.metricType().name(),
                result.aggregation().name(),
                result.value(),
                result.sampleCount(),
                result.window().toMillis(),
                result.computedAt());
    }

    public MetricAggregator.AggregatedResult toAggregatedResult() {
        return new MetricAggregator.AggregatedResult(
                MetricType.valueOf(metricType),
                Aggregation.valueOf(aggregation),
                value,
                sampleCount,
                Duration.ofMillis(windowMillis),
                computedAt);
    }
}
