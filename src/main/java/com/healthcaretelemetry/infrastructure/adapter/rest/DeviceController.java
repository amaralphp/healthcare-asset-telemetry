package com.healthcaretelemetry.infrastructure.adapter.rest;

import com.healthcaretelemetry.application.command.port.input.RegisterDeviceUseCase;
import com.healthcaretelemetry.application.command.port.output.DeviceRepository;
import com.healthcaretelemetry.domain.entity.Device;
import com.healthcaretelemetry.domain.entity.DeviceStatus;
import com.healthcaretelemetry.domain.entity.DeviceType;
import com.healthcaretelemetry.infrastructure.adapter.rest.dto.DeviceRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final RegisterDeviceUseCase registerDevice;
    private final DeviceRepository deviceRepository;

    public DeviceController(RegisterDeviceUseCase registerDevice, DeviceRepository deviceRepository) {
        this.registerDevice = registerDevice;
        this.deviceRepository = deviceRepository;
    }

    @PostMapping
    public ResponseEntity<Device> registerDevice(@Valid @RequestBody DeviceRequest request) {
        var type = DeviceType.fromString(request.deviceType());
        var status = DeviceStatus.fromString(request.status());
        var device = registerDevice.register(request.id(), request.name(), type, request.location(), status);
        return ResponseEntity.status(HttpStatus.CREATED).body(device);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Device> updateDevice(@PathVariable String id, @Valid @RequestBody DeviceRequest request) {
        var type = DeviceType.fromString(request.deviceType());
        var status = DeviceStatus.fromString(request.status());
        var device = registerDevice.updateDevice(id, request.name(), type, request.location(), status);
        return ResponseEntity.ok(device);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Device> getDevice(@PathVariable String id) {
        return deviceRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Device>> getAllDevices() {
        return ResponseEntity.ok(deviceRepository.findAll());
    }
}
