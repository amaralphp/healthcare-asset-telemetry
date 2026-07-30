package com.healthcaretelemetry.domain.service;

import com.healthcaretelemetry.domain.entity.Alert;
import com.healthcaretelemetry.domain.entity.AlertRule;
import com.healthcaretelemetry.domain.entity.AlertSeverity;
import com.healthcaretelemetry.domain.entity.Metric;
import com.healthcaretelemetry.domain.entity.MetricType;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AlertEvaluator {

    private final Map<String, AlertRule> rules = new ConcurrentHashMap<>();

    public AlertEvaluator() {
        initializeDefaultRules();
    }

    private void initializeDefaultRules() {
        registerRule(new AlertRule("high-temp", MetricType.TEMPERATURE,
                com.healthcaretelemetry.domain.entity.Comparison.GREATER_THAN, 39.0,
                AlertSeverity.CRITICAL, true));
        registerRule(new AlertRule("low-oxygen", MetricType.OXYGEN_SATURATION,
                com.healthcaretelemetry.domain.entity.Comparison.LESS_THAN, 90.0,
                AlertSeverity.CRITICAL, true));
        registerRule(new AlertRule("high-heart-rate", MetricType.HEART_RATE,
                com.healthcaretelemetry.domain.entity.Comparison.GREATER_THAN, 120.0,
                AlertSeverity.WARNING, true));
        registerRule(new AlertRule("low-heart-rate", MetricType.HEART_RATE,
                com.healthcaretelemetry.domain.entity.Comparison.LESS_THAN, 50.0,
                AlertSeverity.CRITICAL, true));
        registerRule(new AlertRule("high-respiratory", MetricType.RESPIRATORY_RATE,
                com.healthcaretelemetry.domain.entity.Comparison.GREATER_THAN, 30.0,
                AlertSeverity.WARNING, true));
        registerRule(new AlertRule("low-respiratory", MetricType.RESPIRATORY_RATE,
                com.healthcaretelemetry.domain.entity.Comparison.LESS_THAN, 8.0,
                AlertSeverity.CRITICAL, true));
        registerRule(new AlertRule("high-pressure", MetricType.BLOOD_PRESSURE,
                com.healthcaretelemetry.domain.entity.Comparison.GREATER_THAN, 180.0,
                AlertSeverity.EMERGENCY, true));
        registerRule(new AlertRule("low-pressure", MetricType.BLOOD_PRESSURE,
                com.healthcaretelemetry.domain.entity.Comparison.LESS_THAN, 60.0,
                AlertSeverity.EMERGENCY, true));
    }

    public void registerRule(AlertRule rule) {
        rules.put(rule.id(), rule);
    }

    public void removeRule(String ruleId) {
        rules.remove(ruleId);
    }

    public AlertRule getRule(String ruleId) {
        return rules.get(ruleId);
    }

    public List<AlertRule> getAllRules() {
        return List.copyOf(rules.values());
    }

    public List<Alert> evaluate(Metric metric) {
        var alerts = new ArrayList<Alert>();
        for (var rule : rules.values()) {
            if (rule.metricType() == metric.type() && rule.evaluate(metric.value())) {
                var alert = new Alert(
                        UUID.randomUUID(),
                        metric.deviceId(),
                        rule.id(),
                        rule.severity(),
                        buildAlertMessage(rule, metric),
                        metric.value(),
                        rule.threshold(),
                        Instant.now(),
                        false);
                alerts.add(alert);
            }
        }
        return alerts;
    }

    public List<Alert> evaluateBatch(List<Metric> metrics) {
        var alerts = new ArrayList<Alert>();
        for (var metric : metrics) {
            alerts.addAll(evaluate(metric));
        }
        return alerts;
    }

    private String buildAlertMessage(AlertRule rule, Metric metric) {
        return "Alert [%s]: %s = %.2f %s (threshold: %.2f) on device %s"
                .formatted(rule.severity(), metric.type(), metric.value(), metric.unit(), rule.threshold(), metric.deviceId());
    }
}
