package com.healthcaretelemetry.domain.entity;

public enum Comparison {
    GREATER_THAN,
    LESS_THAN,
    EQUAL_TO,
    OUTSIDE_RANGE;

    public boolean evaluate(double metricValue, double threshold) {
        return switch (this) {
            case GREATER_THAN -> metricValue > threshold;
            case LESS_THAN -> metricValue < threshold;
            case EQUAL_TO -> Math.abs(metricValue - threshold) < 0.0001;
            case OUTSIDE_RANGE -> Math.abs(metricValue) > threshold;
        };
    }
}
