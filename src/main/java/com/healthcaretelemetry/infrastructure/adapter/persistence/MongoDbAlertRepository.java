package com.healthcaretelemetry.infrastructure.adapter.persistence;

import com.healthcaretelemetry.application.query.port.output.AlertQueryRepository;
import com.healthcaretelemetry.domain.entity.Alert;
import com.healthcaretelemetry.domain.entity.AlertSeverity;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class MongoDbAlertRepository implements AlertQueryRepository {

    private final MongoTemplate mongoTemplate;

    public MongoDbAlertRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<Alert> findByDeviceId(String deviceId) {
        var query = Query.query(Criteria.where("deviceId").is(deviceId))
                .with(Sort.by(Sort.Direction.DESC, "timestamp"));
        return mongoTemplate.find(query, AlertDocument.class, "alerts")
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Alert> findBySeverity(AlertSeverity severity) {
        var query = Query.query(Criteria.where("severity").is(severity.name()))
                .with(Sort.by(Sort.Direction.DESC, "timestamp"));
        return mongoTemplate.find(query, AlertDocument.class, "alerts")
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Alert> findByAcknowledged(boolean acknowledged) {
        var query = Query.query(Criteria.where("acknowledged").is(acknowledged))
                .with(Sort.by(Sort.Direction.DESC, "timestamp"));
        return mongoTemplate.find(query, AlertDocument.class, "alerts")
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<Alert> findById(UUID id) {
        var doc = mongoTemplate.findById(id, AlertDocument.class, "alerts");
        return Optional.ofNullable(doc).map(this::toDomain);
    }

    @Override
    public Alert save(Alert alert) {
        mongoTemplate.save(toDocument(alert), "alerts");
        return alert;
    }

    @Override
    public List<Alert> findAll() {
        return mongoTemplate.findAll(AlertDocument.class, "alerts")
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public long countUnacknowledged() {
        var query = Query.query(Criteria.where("acknowledged").is(false));
        return mongoTemplate.count(query, "alerts");
    }

    private AlertDocument toDocument(Alert alert) {
        return new AlertDocument(
                alert.id(),
                alert.deviceId(),
                alert.ruleId(),
                alert.severity().name(),
                alert.message(),
                alert.metricValue(),
                alert.threshold(),
                alert.timestamp(),
                alert.acknowledged());
    }

    private Alert toDomain(AlertDocument doc) {
        return new Alert(
                doc.id(),
                doc.deviceId(),
                doc.ruleId(),
                AlertSeverity.valueOf(doc.severity()),
                doc.message(),
                doc.metricValue(),
                doc.threshold(),
                doc.timestamp(),
                doc.acknowledged());
    }

    record AlertDocument(
            UUID id,
            String deviceId,
            String ruleId,
            String severity,
            String message,
            double metricValue,
            double threshold,
            java.time.Instant timestamp,
            boolean acknowledged) {}
}
