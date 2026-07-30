package com.healthcaretelemetry.infrastructure.adapter.rest;

import com.healthcaretelemetry.application.command.port.input.RecordMetricUseCase;
import com.healthcaretelemetry.application.query.port.input.GetDeviceMetricsQuery;
import com.healthcaretelemetry.domain.entity.Aggregation;
import com.healthcaretelemetry.domain.entity.Metric;
import com.healthcaretelemetry.domain.entity.MetricType;
import com.healthcaretelemetry.domain.service.MetricAggregator;
import com.healthcaretelemetry.infrastructure.adapter.rest.dto.MetricRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/metrics")
public class MetricController {

    private final RecordMetricUseCase recordMetric;
    private final GetDeviceMetricsQuery metricsQuery;

    public MetricController(RecordMetricUseCase recordMetric, GetDeviceMetricsQuery metricsQuery) {
        this.recordMetric = recordMetric;
        this.metricsQuery = metricsQuery;
    }

    @PostMapping
    public ResponseEntity<Metric> recordMetric(@Valid @RequestBody MetricRequest request) {
        var type = MetricType.valueOf(request.metricType().toUpperCase());
        var timestamp = request.timestamp() != null
                ? Instant.parse(request.timestamp())
                : Instant.now();
        var metric = recordMetric.record(request.deviceId(), type, request.value(), timestamp);
        return ResponseEntity.status(HttpStatus.CREATED).body(metric);
    }

    @GetMapping
    public ResponseEntity<List<Metric>> getMetrics(
            @RequestParam String deviceId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {

        var metricType = type != null ? MetricType.valueOf(type.toUpperCase()) : null;
        var fromInstant = from != null ? Instant.parse(from) : null;
        var toInstant = to != null ? Instant.parse(to) : null;
        var metrics = metricsQuery.getMetrics(deviceId, metricType, fromInstant, toInstant);
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/latest")
    public ResponseEntity<List<Metric>> getLatestMetrics(
            @RequestParam String deviceId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(metricsQuery.getLatestMetrics(deviceId, limit));
    }

    @GetMapping("/aggregated")
    public ResponseEntity<MetricAggregator.AggregatedResult> getAggregated(
            @RequestParam String deviceId,
            @RequestParam String type,
            @RequestParam(defaultValue = "AVG") String aggregation,
            @RequestParam(defaultValue = "5") long windowMinutes) {

        var metricType = MetricType.valueOf(type.toUpperCase());
        var agg = Aggregation.valueOf(aggregation.toUpperCase());
        var result = metricsQuery.getAggregated(deviceId, metricType, agg, Duration.ofMinutes(windowMinutes));
        return ResponseEntity.ok(result);
    }
}
