package com.healthcaretelemetry.infrastructure.adapter.kafka;

import com.healthcaretelemetry.application.query.port.output.AlertQueryRepository;
import com.healthcaretelemetry.application.query.port.output.MetricQueryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@KafkaListener(topics = {"${topic.aggregated-metrics}", "${topic.alerts}", "${topic.enriched-metrics}"},
        groupId = "telemetry-persister")
public class MetricEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(MetricEventConsumer.class);

    private final MetricQueryRepository metricQueryRepository;
    private final AlertQueryRepository alertQueryRepository;

    public MetricEventConsumer(MetricQueryRepository metricQueryRepository,
                                AlertQueryRepository alertQueryRepository) {
        this.metricQueryRepository = metricQueryRepository;
        this.alertQueryRepository = alertQueryRepository;
    }

    @KafkaHandler
    public void handleAggregatedMetric(AggregatedMetricEvent event) {
        log.info("Consumed aggregated metric: deviceId={}, type={}, value={}",
                event.deviceId(), event.metricType(), event.value());
    }

    @KafkaHandler
    public void handleAlert(AlertEvent event) {
        log.info("Consumed alert event: deviceId={}, severity={}, message={}",
                event.deviceId(), event.severity(), event.message());
        var alert = event.toDomain();
        alertQueryRepository.save(alert);
    }

    @KafkaHandler
    public void handleEnrichedMetric(EnrichedMetricEvent event) {
        log.debug("Consumed enriched metric: deviceId={}, type={}, value={}, avg={}",
                event.deviceId(), event.metricType(), event.value(), event.movingAverage());
    }

    @KafkaHandler(isDefault = true)
    public void handleUnknown(Object event) {
        log.warn("Received unknown event type: {}", event.getClass().getName());
    }
}
