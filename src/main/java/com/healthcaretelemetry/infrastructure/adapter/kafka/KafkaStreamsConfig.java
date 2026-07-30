package com.healthcaretelemetry.infrastructure.adapter.kafka;

import com.healthcaretelemetry.domain.entity.AlertSeverity;
import com.healthcaretelemetry.domain.service.AlertEvaluator;
import com.healthcaretelemetry.domain.service.MetricAggregator;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.JoinWindows;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.Produced;
import org.apache.kafka.streams.kstream.StreamJoined;
import org.apache.kafka.streams.kstream.TimeWindows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.serializer.JsonSerde;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Configuration
public class KafkaStreamsConfig {

    private static final Logger log = LoggerFactory.getLogger(KafkaStreamsConfig.class);

    private final AlertEvaluator alertEvaluator;
    private final MetricAggregator metricAggregator;

    public KafkaStreamsConfig(AlertEvaluator alertEvaluator, MetricAggregator metricAggregator) {
        this.alertEvaluator = alertEvaluator;
        this.metricAggregator = metricAggregator;
    }

    @Value("${topic.raw-metrics}")
    private String rawMetricsTopic;

    @Value("${topic.aggregated-metrics}")
    private String aggregatedMetricsTopic;

    @Value("${topic.alerts}")
    private String alertsTopic;

    @Bean
    public KStream<String, MetricEvent> telemetryStream(StreamsBuilder streamsBuilder) {
        var metricSerde = new JsonSerde<>(MetricEvent.class);
        var aggregatedSerde = new JsonSerde<>(AggregatedMetricEvent.class);
        var alertSerde = new JsonSerde<>(AlertEvent.class);

        var rawStream = streamsBuilder.stream(
                rawMetricsTopic,
                Consumed.with(Serdes.String(), metricSerde));

        rawStream.peek((key, event) ->
                log.debug("Received raw metric: deviceId={}, type={}, value={}",
                        event.deviceId(), event.metricType(), event.value()));

        var aggregatedStream = aggregateMetrics(rawStream, aggregatedSerde);
        aggregatedStream.to(aggregatedMetricsTopic, Produced.with(Serdes.String(), aggregatedSerde));

        var alertStream = evaluateAlerts(rawStream, alertSerde);
        alertStream.to(alertsTopic, Produced.with(Serdes.String(), alertSerde));

        var enrichedStream = enrichMetrics(rawStream, aggregatedStream);
        enrichedStream.to("enriched-metrics", Produced.with(Serdes.String(), new JsonSerde<>(EnrichedMetricEvent.class)));

        return rawStream;
    }

    private KStream<String, AggregatedMetricEvent> aggregateMetrics(
            KStream<String, MetricEvent> rawStream,
            JsonSerde<AggregatedMetricEvent> aggregatedSerde) {

        return rawStream
                .groupBy((key, event) -> event.deviceId() + ":" + event.metricType(),
                        Grouped.with(Serdes.String(), new JsonSerde<>(MetricEvent.class)))
                .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofMinutes(5)))
                .aggregate(
                        () -> {
                            var now = Instant.now();
                            return new AggregatedMetricEvent("", "", "AVG", 0.0, 0, Duration.ofMinutes(5).toMillis(), now);
                        },
                        (key, event, aggregate) -> {
                            var metric = event.toDomain();
                            var metrics = List.of(metric);
                            var result = metricAggregator.aggregate(metrics, metric.type(),
                                    com.healthcaretelemetry.domain.entity.Aggregation.AVG, Duration.ofMinutes(5));
                            return AggregatedMetricEvent.fromAggregatedResult(event.deviceId(), result);
                        },
                        Materialized.with(Serdes.String(), aggregatedSerde))
                .toStream()
                .map((windowedKey, value) -> {
                    if (value != null && !value.deviceId().isEmpty()) {
                        log.info("Aggregated metrics for device {}: value={}, samples={}",
                                value.deviceId(), value.value(), value.sampleCount());
                        return new KeyValue<>(value.deviceId(), value);
                    }
                    return null;
                });
    }

    private KStream<String, AlertEvent> evaluateAlerts(
            KStream<String, MetricEvent> rawStream,
            JsonSerde<AlertEvent> alertSerde) {

        return rawStream
                .flatMapValues((key, event) -> {
                    var metric = event.toDomain();
                    var alerts = alertEvaluator.evaluate(metric);
                    log.info("Evaluated {} alert rules for device {}, generated {} alerts",
                            alertEvaluator.getAllRules().size(), event.deviceId(), alerts.size());
                    return alerts.stream()
                            .map(AlertEvent::fromDomain)
                            .collect(Collectors.toList());
                })
                .peek((key, alert) -> {
                    if (alert.severity().equals(AlertSeverity.CRITICAL.name())
                            || alert.severity().equals(AlertSeverity.EMERGENCY.name())) {
                        log.warn("URGENT ALERT: deviceId={}, severity={}, message={}",
                                alert.deviceId(), alert.severity(), alert.message());
                    }
                });
    }

    private KStream<String, EnrichedMetricEvent> enrichMetrics(
            KStream<String, MetricEvent> rawStream,
            KStream<String, AggregatedMetricEvent> aggregatedStream) {

        return rawStream.join(
                aggregatedStream,
                (metric, aggregated) -> new EnrichedMetricEvent(
                        UUID.randomUUID(),
                        metric.deviceId(),
                        metric.metricType(),
                        metric.value(),
                        metric.unit(),
                        metric.timestamp(),
                        aggregated.value(),
                        0.0,
                        aggregated.sampleCount()),
                JoinWindows.ofTimeDifferenceWithNoGrace(Duration.ofMinutes(1)),
                StreamJoined.with(Serdes.String(),
                        new JsonSerde<>(MetricEvent.class),
                        new JsonSerde<>(AggregatedMetricEvent.class)));
    }
}
