package com.healthcaretelemetry.application.query.usecase;

import com.healthcaretelemetry.application.query.port.input.GetDeviceMetricsQuery;
import com.healthcaretelemetry.application.query.port.output.MetricQueryRepository;
import com.healthcaretelemetry.domain.entity.Aggregation;
import com.healthcaretelemetry.domain.entity.Metric;
import com.healthcaretelemetry.domain.entity.MetricType;
import com.healthcaretelemetry.domain.service.MetricAggregator;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

public class GetDeviceMetricsService implements GetDeviceMetricsQuery {

    private final MetricQueryRepository metricRepository;
    private final MetricAggregator aggregator;

    public GetDeviceMetricsService(MetricQueryRepository metricRepository, MetricAggregator aggregator) {
        this.metricRepository = metricRepository;
        this.aggregator = aggregator;
    }

    @Override
    public List<Metric> getMetrics(String deviceId, MetricType type, Instant from, Instant to) {
        Instant effectiveFrom = from != null ? from : Instant.now().minus(Duration.ofHours(1));
        Instant effectiveTo = to != null ? to : Instant.now();
        if (type != null) {
            return metricRepository.findByDeviceIdAndTypeAndTimestampBetween(deviceId, type, effectiveFrom, effectiveTo);
        }
        return metricRepository.findByDeviceId(deviceId).stream()
                .filter(m -> !m.timestamp().isBefore(effectiveFrom) && !m.timestamp().isAfter(effectiveTo))
                .toList();
    }

    @Override
    public List<Metric> getLatestMetrics(String deviceId, int limit) {
        return metricRepository.findLatestByDeviceId(deviceId, limit);
    }

    @Override
    public MetricAggregator.AggregatedResult getAggregated(String deviceId, MetricType type, Aggregation aggregation, Duration window) {
        var metrics = metricRepository.findByDeviceId(deviceId);
        return aggregator.aggregate(metrics, type, aggregation, window);
    }

    @Override
    public List<MetricAggregator.AggregatedResult> getAllAggregated(String deviceId, Duration window) {
        var metrics = metricRepository.findByDeviceId(deviceId);
        var result = aggregator.aggregateAll(metrics, Aggregation.AVG, window);
        return List.copyOf(result.values());
    }
}
