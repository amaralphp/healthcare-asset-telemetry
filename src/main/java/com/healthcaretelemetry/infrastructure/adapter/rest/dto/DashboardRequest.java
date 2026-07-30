package com.healthcaretelemetry.infrastructure.adapter.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record DashboardRequest(
        @NotBlank String id,
        @NotBlank String name,
        List<String> deviceIds,
        @NotEmpty List<WidgetRequest> widgets) {

    public DashboardRequest {
        if (deviceIds == null) deviceIds = List.of();
    }

    public record WidgetRequest(
            @NotBlank String type,
            @NotBlank String metricType,
            String aggregation,
            Long periodMinutes) {

        public WidgetRequest {
            if (aggregation == null) aggregation = "AVG";
            if (periodMinutes == null) periodMinutes = 5L;
        }
    }
}
