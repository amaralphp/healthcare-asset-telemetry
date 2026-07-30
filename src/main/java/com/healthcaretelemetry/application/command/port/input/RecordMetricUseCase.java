package com.healthcaretelemetry.application.command.port.input;

import com.healthcaretelemetry.domain.entity.Metric;
import com.healthcaretelemetry.domain.entity.MetricType;

import java.time.Instant;

public interface RecordMetricUseCase {
    Metric record(String deviceId, MetricType type, double value);
    Metric record(String deviceId, MetricType type, double value, Instant timestamp);
}
