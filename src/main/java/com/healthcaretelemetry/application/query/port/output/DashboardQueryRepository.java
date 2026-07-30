package com.healthcaretelemetry.application.query.port.output;

import com.healthcaretelemetry.domain.entity.Dashboard;

import java.util.List;
import java.util.Optional;

public interface DashboardQueryRepository {
    Dashboard save(Dashboard dashboard);
    Optional<Dashboard> findById(String id);
    List<Dashboard> findAll();
    boolean existsById(String id);
    void deleteById(String id);
}
