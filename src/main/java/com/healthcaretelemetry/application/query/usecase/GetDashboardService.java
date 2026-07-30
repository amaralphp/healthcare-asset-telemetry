package com.healthcaretelemetry.application.query.usecase;

import com.healthcaretelemetry.application.query.port.input.GetDashboardQuery;
import com.healthcaretelemetry.application.query.port.output.DashboardQueryRepository;
import com.healthcaretelemetry.application.query.port.output.MetricQueryRepository;
import com.healthcaretelemetry.domain.entity.Aggregation;
import com.healthcaretelemetry.domain.entity.Dashboard;
import com.healthcaretelemetry.domain.entity.DashboardWidget;
import com.healthcaretelemetry.domain.entity.MetricType;
import com.healthcaretelemetry.domain.service.MetricAggregator;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GetDashboardService implements GetDashboardQuery {

    private final DashboardQueryRepository dashboardRepository;
    private final MetricQueryRepository metricRepository;
    private final MetricAggregator aggregator;

    public GetDashboardService(DashboardQueryRepository dashboardRepository,
                                MetricQueryRepository metricRepository,
                                MetricAggregator aggregator) {
        this.dashboardRepository = dashboardRepository;
        this.metricRepository = metricRepository;
        this.aggregator = aggregator;
    }

    @Override
    public Dashboard createDashboard(String id, String name, List<String> deviceIds, List<DashboardWidget> widgets) {
        var dashboard = new Dashboard(id, name, deviceIds, widgets, Instant.now());
        return dashboardRepository.save(dashboard);
    }

    @Override
    public Optional<Dashboard> getDashboardById(String id) {
        return dashboardRepository.findById(id);
    }

    @Override
    public List<Dashboard> getAllDashboards() {
        return dashboardRepository.findAll();
    }

    @Override
    public List<MetricAggregator.AggregatedResult> getDashboardData(String dashboardId) {
        var dashboard = dashboardRepository.findById(dashboardId)
                .orElseThrow(() -> new IllegalArgumentException("Dashboard not found: " + dashboardId));

        var results = new ArrayList<MetricAggregator.AggregatedResult>();
        for (var widget : dashboard.widgets()) {
            for (var deviceId : dashboard.deviceIds()) {
                var metrics = metricRepository.findByDeviceId(deviceId);
                var result = aggregator.aggregate(metrics, widget.metricType(), widget.aggregation(), widget.period());
                results.add(result);
            }
        }
        return results;
    }
}
