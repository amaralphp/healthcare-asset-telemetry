package com.healthcaretelemetry.infrastructure.adapter.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class MetricEventProducer {

    private static final Logger log = LoggerFactory.getLogger(MetricEventProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String rawMetricsTopic;

    public MetricEventProducer(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${topic.raw-metrics}") String rawMetricsTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.rawMetricsTopic = rawMetricsTopic;
    }

    public CompletableFuture<SendResult<String, Object>> send(MetricEvent event) {
        log.info("Sending metric event: deviceId={}, type={}, value={}", event.deviceId(), event.metricType(), event.value());
        var future = kafkaTemplate.send(rawMetricsTopic, event.deviceId(), event);
        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to send metric event: deviceId={}, error={}", event.deviceId(), ex.getMessage(), ex);
            } else {
                log.debug("Metric event sent successfully: offset={}", result.getRecordMetadata().offset());
            }
        });
        return future;
    }

    public CompletableFuture<SendResult<String, Object>> sendDeviceEvent(DeviceEvent event) {
        return kafkaTemplate.send("device-events", event.id(), event);
    }
}
