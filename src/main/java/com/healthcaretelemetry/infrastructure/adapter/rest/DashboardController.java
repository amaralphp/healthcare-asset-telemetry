package com.healthcaretelemetry.infrastructure.adapter.rest;

import com.healthcaretelemetry.application.query.port.input.GetDashboardQuery;
import com.healthcaretelemetry.domain.entity.Aggregation;
import com.healthcaretelemetry.domain.entity.Dashboard;
import com.healthcaretelemetry.domain.entity.DashboardWidget;
import com.healthcaretelemetry.domain.entity.MetricType;
import com.healthcaretelemetry.domain.service.MetricAggregator;
import com.healthcaretelemetry.infrastructure.adapter.rest.dto.DashboardRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/api/dashboards")
public class DashboardController {

    private final GetDashboardQuery dashboardQuery;

    public DashboardController(GetDashboardQuery dashboardQuery) {
        this.dashboardQuery = dashboardQuery;
    }

    @PostMapping
    public ResponseEntity<Dashboard> createDashboard(@Valid @RequestBody DashboardRequest request) {
        var widgets = request.widgets().stream()
                .map(w -> new DashboardWidget(
                        w.type(),
                        MetricType.valueOf(w.metricType().toUpperCase()),
                        Aggregation.valueOf(w.aggregation().toUpperCase()),
                        Duration.ofMinutes(w.periodMinutes())))
                .toList();
        var dashboard = dashboardQuery.createDashboard(
                request.id(), request.name(), request.deviceIds(), widgets);
        return ResponseEntity.status(HttpStatus.CREATED).body(dashboard);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Dashboard> getDashboard(@PathVariable String id) {
        return dashboardQuery.getDashboardById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Dashboard>> getAllDashboards() {
        return ResponseEntity.ok(dashboardQuery.getAllDashboards());
    }

    @GetMapping("/{id}/data")
    public ResponseEntity<List<MetricAggregator.AggregatedResult>> getDashboardData(@PathVariable String id) {
        var data = dashboardQuery.getDashboardData(id);
        return ResponseEntity.ok(data);
    }
}
