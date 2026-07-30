package com.healthcaretelemetry.application.command.usecase;

import com.healthcaretelemetry.application.command.port.input.RecordMetricUseCase;
import com.healthcaretelemetry.application.command.port.output.DeviceRepository;
import com.healthcaretelemetry.domain.entity.Metric;
import com.healthcaretelemetry.domain.entity.MetricType;
import com.healthcaretelemetry.infrastructure.adapter.kafka.MetricEvent;
import com.healthcaretelemetry.infrastructure.adapter.kafka.MetricEventProducer;

import java.time.Instant;

public class RecordMetricService implements RecordMetricUseCase {

    private final DeviceRepository deviceRepository;
    private final MetricEventProducer eventProducer;

    public RecordMetricService(DeviceRepository deviceRepository, MetricEventProducer eventProducer) {
        this.deviceRepository = deviceRepository;
        this.eventProducer = eventProducer;
    }

    @Override
    public Metric record(String deviceId, MetricType type, double value) {
        return record(deviceId, type, value, Instant.now());
    }

    @Override
    public Metric record(String deviceId, MetricType type, double value, Instant timestamp) {
        if (!deviceRepository.existsById(deviceId)) {
            throw new IllegalArgumentException("Device not found: " + deviceId);
        }

        var metric = new Metric(deviceId, type, value, timestamp);
        var event = MetricEvent.fromDomain(metric);
        eventProducer.send(event);
        return metric;
    }
}
