package com.healthcaretelemetry.infrastructure.adapter.persistence;

import com.healthcaretelemetry.application.query.port.output.MetricQueryRepository;
import com.healthcaretelemetry.domain.entity.Metric;
import com.healthcaretelemetry.domain.entity.MetricType;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class MongoDbMetricRepository implements MetricQueryRepository {

    private final MongoTemplate mongoTemplate;

    public MongoDbMetricRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<Metric> findByDeviceIdAndTypeAndTimestampBetween(String deviceId, MetricType type, Instant from, Instant to) {
        var criteria = Criteria.where("deviceId").is(deviceId)
                .and("metricType").is(type.name())
                .and("timestamp").gte(from).lte(to);
        var query = Query.query(criteria).with(Sort.by(Sort.Direction.DESC, "timestamp"));
        return mongoTemplate.find(query, MetricDocument.class, "metrics")
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Metric> findLatestByDeviceId(String deviceId, int limit) {
        var criteria = Criteria.where("deviceId").is(deviceId);
        var query = Query.query(criteria)
                .with(Sort.by(Sort.Direction.DESC, "timestamp"))
                .limit(limit);
        return mongoTemplate.find(query, MetricDocument.class, "metrics")
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Metric> findByDeviceId(String deviceId) {
        var query = Query.query(Criteria.where("deviceId").is(deviceId))
                .with(Sort.by(Sort.Direction.DESC, "timestamp"));
        return mongoTemplate.find(query, MetricDocument.class, "metrics")
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<Metric> findById(UUID id) {
        var doc = mongoTemplate.findById(id, MetricDocument.class, "metrics");
        return Optional.ofNullable(doc).map(this::toDomain);
    }

    @Override
    public void save(Metric metric) {
        mongoTemplate.save(toDocument(metric), "metrics");
    }

    @Override
    public void saveAll(List<Metric> metrics) {
        var docs = metrics.stream().map(this::toDocument).toList();
        mongoTemplate.insertAll(docs);
    }

    @Override
    public long countByDeviceId(String deviceId) {
        var query = Query.query(Criteria.where("deviceId").is(deviceId));
        return mongoTemplate.count(query, "metrics");
    }

    private MetricDocument toDocument(Metric metric) {
        return new MetricDocument(
                metric.id(),
                metric.deviceId(),
                metric.type().name(),
                metric.value(),
                metric.unit(),
                metric.timestamp());
    }

    private Metric toDomain(MetricDocument doc) {
        return new Metric(
                doc.id(),
                doc.deviceId(),
                MetricType.valueOf(doc.metricType()),
                doc.value(),
                doc.unit(),
                doc.timestamp());
    }

    record MetricDocument(
            UUID id,
            String deviceId,
            String metricType,
            double value,
            String unit,
            Instant timestamp) {}
}
