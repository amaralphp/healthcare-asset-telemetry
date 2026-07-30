package com.healthcaretelemetry.infrastructure.adapter.persistence;

import com.healthcaretelemetry.application.query.port.output.DashboardQueryRepository;
import com.healthcaretelemetry.domain.entity.Aggregation;
import com.healthcaretelemetry.domain.entity.Dashboard;
import com.healthcaretelemetry.domain.entity.DashboardWidget;
import com.healthcaretelemetry.domain.entity.MetricType;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public class MongoDbDashboardRepository implements DashboardQueryRepository {

    private final MongoTemplate mongoTemplate;

    public MongoDbDashboardRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Dashboard save(Dashboard dashboard) {
        mongoTemplate.save(toDocument(dashboard), "dashboards");
        return dashboard;
    }

    @Override
    public Optional<Dashboard> findById(String id) {
        var doc = mongoTemplate.findById(id, DashboardDocument.class, "dashboards");
        return Optional.ofNullable(doc).map(this::toDomain);
    }

    @Override
    public List<Dashboard> findAll() {
        return mongoTemplate.findAll(DashboardDocument.class, "dashboards")
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public boolean existsById(String id) {
        var query = Query.query(Criteria.where("_id").is(id));
        return mongoTemplate.exists(query, "dashboards");
    }

    @Override
    public void deleteById(String id) {
        var query = Query.query(Criteria.where("_id").is(id));
        mongoTemplate.remove(query, "dashboards");
    }

    private DashboardDocument toDocument(Dashboard dashboard) {
        var widgetDocs = dashboard.widgets().stream()
                .map(w -> new WidgetDocument(
                        w.type(),
                        w.metricType().name(),
                        w.aggregation().name(),
                        w.period().toMillis()))
                .toList();
        return new DashboardDocument(
                dashboard.id(),
                dashboard.name(),
                dashboard.deviceIds(),
                widgetDocs,
                dashboard.createdAt());
    }

    private Dashboard toDomain(DashboardDocument doc) {
        var widgets = doc.widgets().stream()
                .map(w -> new DashboardWidget(
                        w.type(),
                        MetricType.valueOf(w.metricType()),
                        Aggregation.valueOf(w.aggregation()),
                        Duration.ofMillis(w.periodMillis())))
                .toList();
        return new Dashboard(
                doc.id(),
                doc.name(),
                doc.deviceIds(),
                widgets,
                doc.createdAt());
    }

    record DashboardDocument(
            String id,
            String name,
            List<String> deviceIds,
            List<WidgetDocument> widgets,
            Instant createdAt) {}

    record WidgetDocument(
            String type,
            String metricType,
            String aggregation,
            long periodMillis) {}
}
