package com.healthcaretelemetry.application.query.port.output;

import com.healthcaretelemetry.domain.entity.Metric;
import com.healthcaretelemetry.domain.entity.MetricType;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MetricQueryRepository {
    List<Metric> findByDeviceIdAndTypeAndTimestampBetween(String deviceId, MetricType type, Instant from, Instant to);
    List<Metric> findLatestByDeviceId(String deviceId, int limit);
    List<Metric> findByDeviceId(String deviceId);
    Optional<Metric> findById(UUID id);
    void save(Metric metric);
    void saveAll(List<Metric> metrics);
    long countByDeviceId(String deviceId);
}
