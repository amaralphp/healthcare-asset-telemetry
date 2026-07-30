package com.healthcaretelemetry.domain.service;

import com.healthcaretelemetry.domain.entity.Aggregation;
import com.healthcaretelemetry.domain.entity.Metric;
import com.healthcaretelemetry.domain.entity.MetricType;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MetricAggregator {

    public AggregatedResult aggregate(List<Metric> metrics, MetricType type, Aggregation aggregation, Duration window) {
        var filtered = metrics.stream()
                .filter(m -> m.type() == type)
                .filter(m -> m.timestamp().isAfter(Instant.now().minus(window)))
                .toList();

        if (filtered.isEmpty()) {
            return new AggregatedResult(type, aggregation, 0.0, 0, window, Instant.now());
        }

        var values = filtered.stream().mapToDouble(Metric::value).toArray();
        var stats = filtered.stream().collect(Collectors.summarizingDouble(Metric::value));

        double result = switch (aggregation) {
            case AVG -> stats.getAverage();
            case MIN -> stats.getMin();
            case MAX -> stats.getMax();
            case SUM -> stats.getSum();
            case COUNT -> (double) stats.getCount();
            case P95 -> percentile(values, 95.0);
            case P99 -> percentile(values, 99.0);
        };

        return new AggregatedResult(type, aggregation, result, filtered.size(), window, Instant.now());
    }

    public Map<MetricType, AggregatedResult> aggregateAll(List<Metric> metrics, Aggregation aggregation, Duration window) {
        return metrics.stream()
                .map(Metric::type)
                .distinct()
                .collect(Collectors.toMap(
                        type -> type,
                        type -> aggregate(metrics, type, aggregation, window)));
    }

    private double percentile(double[] values, double percentile) {
        if (values.length == 0) return 0.0;
        var sorted = values.clone();
        java.util.Arrays.sort(sorted);
        int index = (int) Math.ceil(percentile / 100.0 * sorted.length) - 1;
        return sorted[Math.max(0, Math.min(index, sorted.length - 1))];
    }

    public record AggregatedResult(
            MetricType metricType,
            Aggregation aggregation,
            double value,
            long sampleCount,
            Duration window,
            Instant computedAt) {

        public AggregatedResult {
            if (metricType == null) throw new IllegalArgumentException("metricType must not be null");
            if (aggregation == null) throw new IllegalArgumentException("aggregation must not be null");
            if (window == null) window = Duration.ofMinutes(5);
            if (computedAt == null) computedAt = Instant.now();
        }
    }
}
