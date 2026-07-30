package com.healthcaretelemetry.application.command.port.input;

import com.healthcaretelemetry.domain.entity.Device;
import com.healthcaretelemetry.domain.entity.DeviceStatus;
import com.healthcaretelemetry.domain.entity.DeviceType;

public interface RegisterDeviceUseCase {
    Device register(String id, String name, DeviceType type, String location);
    Device register(String id, String name, DeviceType type, String location, DeviceStatus status);
    Device updateDevice(String id, String name, DeviceType type, String location, DeviceStatus status);
}
