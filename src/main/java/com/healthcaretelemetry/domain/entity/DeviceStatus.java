package com.healthcaretelemetry.domain.entity;

public sealed interface DeviceStatus permits DeviceStatus.Online, DeviceStatus.Offline, DeviceStatus.Maintenance, DeviceStatus.Alert {
    String name();

    record Online() implements DeviceStatus {
        @Override public String name() { return "ONLINE"; }
    }

    record Offline() implements DeviceStatus {
        @Override public String name() { return "OFFLINE"; }
    }

    record Maintenance() implements DeviceStatus {
        @Override public String name() { return "MAINTENANCE"; }
    }

    record Alert() implements DeviceStatus {
        @Override public String name() { return "ALERT"; }
    }

    static DeviceStatus fromString(String status) {
        return switch (status.toUpperCase()) {
            case "ONLINE" -> new Online();
            case "OFFLINE" -> new Offline();
            case "MAINTENANCE" -> new Maintenance();
            case "ALERT" -> new Alert();
            default -> throw new IllegalArgumentException("Unknown device status: " + status);
        };
    }
}
