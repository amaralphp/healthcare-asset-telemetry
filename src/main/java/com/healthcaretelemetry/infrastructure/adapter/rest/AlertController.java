package com.healthcaretelemetry.infrastructure.adapter.rest;

import com.healthcaretelemetry.application.query.port.input.GetActiveAlertsQuery;
import com.healthcaretelemetry.domain.entity.Alert;
import com.healthcaretelemetry.domain.entity.AlertSeverity;
import com.healthcaretelemetry.infrastructure.adapter.rest.dto.AlertResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final GetActiveAlertsQuery alertsQuery;

    public AlertController(GetActiveAlertsQuery alertsQuery) {
        this.alertsQuery = alertsQuery;
    }

    @GetMapping
    public ResponseEntity<List<AlertResponse>> getAlerts(
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String severity) {

        List<Alert> alerts;
        if (deviceId != null) {
            alerts = alertsQuery.getAlertsByDevice(deviceId);
        } else if (severity != null) {
            alerts = alertsQuery.getAlertsBySeverity(AlertSeverity.valueOf(severity.toUpperCase()));
        } else {
            alerts = alertsQuery.getActiveAlerts();
        }
        var response = alerts.stream().map(AlertResponse::fromDomain).toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    public ResponseEntity<List<AlertResponse>> getAllAlerts() {
        var alerts = alertsQuery.getAllAlerts().stream().map(AlertResponse::fromDomain).toList();
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlertResponse> getAlert(@PathVariable UUID id) {
        return alertsQuery.getAlertById(id)
                .map(alert -> ResponseEntity.ok(AlertResponse.fromDomain(alert)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/acknowledge")
    public ResponseEntity<AlertResponse> acknowledgeAlert(@PathVariable UUID id) {
        var alert = alertsQuery.acknowledgeAlert(id);
        return ResponseEntity.ok(AlertResponse.fromDomain(alert));
    }
}
