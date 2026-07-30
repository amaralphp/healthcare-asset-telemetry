package com.healthcaretelemetry.infrastructure.adapter.persistence;

import com.healthcaretelemetry.application.command.port.output.DeviceRepository;
import com.healthcaretelemetry.domain.entity.Device;
import com.healthcaretelemetry.domain.entity.DeviceStatus;
import com.healthcaretelemetry.domain.entity.DeviceType;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public class MongoDbDeviceRepository implements DeviceRepository {

    private final MongoTemplate mongoTemplate;

    public MongoDbDeviceRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Device save(Device device) {
        var doc = toDocument(device);
        mongoTemplate.save(doc, "devices");
        return device;
    }

    @Override
    public Optional<Device> findById(String id) {
        var doc = mongoTemplate.findById(id, DeviceDocument.class, "devices");
        return Optional.ofNullable(doc).map(this::toDomain);
    }

    @Override
    public List<Device> findAll() {
        return mongoTemplate.findAll(DeviceDocument.class, "devices")
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public boolean existsById(String id) {
        var query = Query.query(Criteria.where("_id").is(id));
        return mongoTemplate.exists(query, "devices");
    }

    @Override
    public void deleteById(String id) {
        var query = Query.query(Criteria.where("_id").is(id));
        mongoTemplate.remove(query, "devices");
    }

    private DeviceDocument toDocument(Device device) {
        return new DeviceDocument(
                device.id(),
                device.name(),
                device.type().getClass().getSimpleName().toUpperCase(),
                device.location(),
                device.status().getClass().getSimpleName().toUpperCase(),
                device.createdAt(),
                device.updatedAt());
    }

    private Device toDomain(DeviceDocument doc) {
        return new Device(
                doc.id(),
                doc.name(),
                DeviceType.fromString(doc.deviceType()),
                doc.location(),
                DeviceStatus.fromString(doc.status()),
                List.of(),
                doc.createdAt(),
                doc.updatedAt());
    }

    record DeviceDocument(
            String id,
            String name,
            String deviceType,
            String location,
            String status,
            Instant createdAt,
            Instant updatedAt) {}
}
