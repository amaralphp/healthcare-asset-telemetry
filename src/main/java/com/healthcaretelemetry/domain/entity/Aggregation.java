package com.healthcaretelemetry.domain.entity;

public enum Aggregation {
    AVG,
    MIN,
    MAX,
    SUM,
    COUNT,
    P95,
    P99;

    public boolean requiresSorting() {
        return this == P95 || this == P99;
    }
}
