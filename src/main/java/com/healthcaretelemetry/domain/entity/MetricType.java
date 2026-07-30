package com.healthcaretelemetry.domain.entity;

public enum MetricType {
    TEMPERATURE,
    HEART_RATE,
    OXYGEN_SATURATION,
    BLOOD_PRESSURE,
    RESPIRATORY_RATE,
    PRESSURE,
    FLOW_RATE;

    public String unit() {
        return switch (this) {
            case TEMPERATURE -> "°C";
            case HEART_RATE -> "bpm";
            case OXYGEN_SATURATION -> "%";
            case BLOOD_PRESSURE -> "mmHg";
            case RESPIRATORY_RATE -> "breaths/min";
            case PRESSURE -> "cmH2O";
            case FLOW_RATE -> "L/min";
        };
    }
}
