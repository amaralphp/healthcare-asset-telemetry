package com.healthcaretelemetry.infrastructure.adapter.kafka;

import com.healthcaretelemetry.domain.entity.Device;
import com.healthcaretelemetry.domain.entity.DeviceStatus;
import com.healthcaretelemetry.domain.entity.DeviceType;

import java.time.Instant;

public record DeviceEvent(
        String id,
        String name,
        String deviceType,
        String location,
        String status,
        String eventType,
        Instant timestamp) {

    public static DeviceEvent fromDomain(Device device, String eventType) {
        return new DeviceEvent(
                device.id(),
                device.name(),
                device.type().getClass().getInterfaces().length > 0
                        ? device.type().getClass().getSimpleName().toUpperCase()
                        : "UNKNOWN",
                device.location(),
                device.status().getClass().getSimpleName().toUpperCase(),
                eventType,
                Instant.now());
    }

    public static DeviceEvent created(Device device) {
        return fromDomain(device, "CREATED");
    }

    public static DeviceEvent updated(Device device) {
        return fromDomain(device, "UPDATED");
    }
}
