package com.healthcaretelemetry.domain.entity;

public enum AlertSeverity {
    INFO,
    WARNING,
    CRITICAL,
    EMERGENCY;

    public boolean isUrgent() {
        return this == CRITICAL || this == EMERGENCY;
    }
}
