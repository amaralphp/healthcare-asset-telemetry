package com.healthcaretelemetry.infrastructure.adapter.rest.dto;

import jakarta.validation.constraints.NotBlank;

public record DeviceRequest(
        @NotBlank String id,
        @NotBlank String name,
        @NotBlank String deviceType,
        String location,
        String status) {

    public DeviceRequest {
        if (location == null) location = "UNKNOWN";
        if (status == null) status = "ONLINE";
    }
}
