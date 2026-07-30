package com.healthcaretelemetry.application.query.port.input;

import com.healthcaretelemetry.domain.entity.Aggregation;
import com.healthcaretelemetry.domain.entity.Metric;
import com.healthcaretelemetry.domain.entity.MetricType;
import com.healthcaretelemetry.domain.service.MetricAggregator;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

public interface GetDeviceMetricsQuery {
    List<Metric> getMetrics(String deviceId, MetricType type, Instant from, Instant to);
    List<Metric> getLatestMetrics(String deviceId, int limit);
    MetricAggregator.AggregatedResult getAggregated(String deviceId, MetricType type, Aggregation aggregation, Duration window);
    List<MetricAggregator.AggregatedResult> getAllAggregated(String deviceId, Duration window);
}
