package com.healthcaretelemetry.application.command.port.output;

import com.healthcaretelemetry.domain.entity.Device;

import java.util.List;
import java.util.Optional;

public interface DeviceRepository {
    Device save(Device device);
    Optional<Device> findById(String id);
    List<Device> findAll();
    boolean existsById(String id);
    void deleteById(String id);
}
