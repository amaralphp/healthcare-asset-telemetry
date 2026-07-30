package com.healthcaretelemetry.application.command.usecase;

import com.healthcaretelemetry.application.command.port.input.RegisterDeviceUseCase;
import com.healthcaretelemetry.application.command.port.output.DeviceRepository;
import com.healthcaretelemetry.domain.entity.Device;
import com.healthcaretelemetry.domain.entity.DeviceStatus;
import com.healthcaretelemetry.domain.entity.DeviceType;

import java.time.Instant;
import java.util.List;

public class RegisterDeviceService implements RegisterDeviceUseCase {

    private final DeviceRepository repository;

    public RegisterDeviceService(DeviceRepository repository) {
        this.repository = repository;
    }

    @Override
    public Device register(String id, String name, DeviceType type, String location) {
        return register(id, name, type, location, new DeviceStatus.Online());
    }

    @Override
    public Device register(String id, String name, DeviceType type, String location, DeviceStatus status) {
        var device = new Device(id, name, type, location, status, List.of(), Instant.now(), Instant.now());
        return repository.save(device);
    }

    @Override
    public Device updateDevice(String id, String name, DeviceType type, String location, DeviceStatus status) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Device not found: " + id));
        var updated = new Device(existing.id(), name, type, location, status, existing.metrics(), existing.createdAt(), Instant.now());
        return repository.save(updated);
    }
}
