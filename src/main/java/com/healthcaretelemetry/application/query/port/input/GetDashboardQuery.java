package com.healthcaretelemetry.application.query.port.input;

import com.healthcaretelemetry.domain.entity.Dashboard;
import com.healthcaretelemetry.domain.entity.DashboardWidget;
import com.healthcaretelemetry.domain.service.MetricAggregator;

import java.util.List;
import java.util.Optional;

public interface GetDashboardQuery {
    Dashboard createDashboard(String id, String name, List<String> deviceIds, List<DashboardWidget> widgets);
    Optional<Dashboard> getDashboardById(String id);
    List<Dashboard> getAllDashboards();
    List<MetricAggregator.AggregatedResult> getDashboardData(String dashboardId);
}
