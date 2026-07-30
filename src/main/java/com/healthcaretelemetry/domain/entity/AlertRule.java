package com.healthcaretelemetry.domain.entity;

public record AlertRule(
        String id,
        MetricType metricType,
        Comparison operator,
        double threshold,
        AlertSeverity severity,
        boolean enabled) {

    public AlertRule {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("rule id must not be blank");
        }
        if (metricType == null) {
            throw new IllegalArgumentException("metricType must not be null");
        }
        if (operator == null) {
            throw new IllegalArgumentException("operator must not be null");
        }
        if (severity == null) {
            severity = AlertSeverity.WARNING;
        }
    }

    public AlertRule withEnabled(boolean enabled) {
        return new AlertRule(id, metricType, operator, threshold, severity, enabled);
    }

    public boolean evaluate(double metricValue) {
        if (!enabled) return false;
        return operator.evaluate(metricValue, threshold);
    }
}
