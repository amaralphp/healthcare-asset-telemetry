package com.healthcaretelemetry.domain.entity;

import java.time.Duration;

public record DashboardWidget(
        String type,
        MetricType metricType,
        Aggregation aggregation,
        Duration period) {

    public DashboardWidget {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("widget type must not be blank");
        }
        if (metricType == null) {
            throw new IllegalArgumentException("metricType must not be null");
        }
        if (aggregation == null) {
            aggregation = Aggregation.AVG;
        }
        if (period == null) {
            period = Duration.ofMinutes(5);
        }
    }
}
