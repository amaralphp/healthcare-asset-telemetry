package com.healthcaretelemetry.domain.entity;

public sealed interface DeviceType permits DeviceType.Ventilator, DeviceType.HeartMonitor, DeviceType.InfusionPump, DeviceType.Bed {
    String name();
    String category();

    record Ventilator() implements DeviceType {
        @Override public String name() { return "VENTILATOR"; }
        @Override public String category() { return "RESPIRATORY"; }
    }

    record HeartMonitor() implements DeviceType {
        @Override public String name() { return "HEART_MONITOR"; }
        @Override public String category() { return "CARDIAC"; }
    }

    record InfusionPump() implements DeviceType {
        @Override public String name() { return "INFUSION_PUMP"; }
        @Override public String category() { return "INFUSION"; }
    }

    record Bed() implements DeviceType {
        @Override public String name() { return "BED"; }
        @Override public String category() { return "PATIENT_SUPPORT"; }
    }

    static DeviceType fromString(String type) {
        return switch (type.toUpperCase()) {
            case "VENTILATOR" -> new Ventilator();
            case "HEART_MONITOR" -> new HeartMonitor();
            case "INFUSION_PUMP" -> new InfusionPump();
            case "BED" -> new Bed();
            default -> throw new IllegalArgumentException("Unknown device type: " + type);
        };
    }
}
