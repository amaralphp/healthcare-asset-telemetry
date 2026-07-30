# Healthcare Asset Telemetry

Real-time asset telemetry processing system for healthcare environments using Kafka Streams, MongoDB, and Clean Architecture with CQRS.

## Architecture

```
┌──────────────────────────────────────────────────────────────┐
│                     REST Controllers                          │
├──────────────────────────────────────────────────────────────┤
│                    Application Layer (CQRS)                    │
│  ┌──────────────────────┐   ┌──────────────────────────────┐  │
│  │    Command Side      │   │        Query Side             │  │
│  │  (RegisterDevice,   │   │  (GetMetrics, GetAlerts,     │  │
│  │   RecordMetric)     │   │   GetDashboard)               │  │
│  └──────────┬───────────┘   └─────────────┬────────────────┘  │
├──────────────┼──────────────────────────────┼────────────────┤
│  ┌───────────┴───────────┐  ┌───────────────┴─────────────┐  │
│  │  Kafka Event Bus     │  │   MongoDB Read Models        │  │
│  │  (Command Sink)      │  │   (Metrics, Alerts,         │  │
│  │                      │  │    Dashboards)               │  │
│  └───────────────────────┘  └─────────────────────────────┘  │
│                       Kafka Streams                           │
│  (raw-metrics → aggregate → alerts → enriched-metrics)       │
└──────────────────────────────────────────────────────────────┘
```

## Tech Stack

- **Java 21** with records, sealed classes, pattern matching
- **Spring Boot 3.3.5**
- **Kafka Streams** for real-time metric aggregation and alert evaluation
- **MongoDB 7.0** for persistence (write/read models)
- **CQRS** pattern separating command and query responsibilities
- **Clean Architecture** with domain/application/infrastructure layers
- **Testcontainers** for integration testing
- **JaCoCo** with 80% instruction coverage

## Prerequisites

- JDK 21+
- Docker & Docker Compose
- Maven 3.9+

## Quick Start

```bash
# Start infrastructure
docker compose up -d mongo zookeeper kafka

# Build and run
mvn clean package -DskipTests
java -jar target/healthcare-asset-telemetry-1.0.0.jar

# Or run all services
docker compose up -d
```

## API Endpoints

### Devices
- `POST /api/devices` - Register a new device
- `PUT /api/devices/{id}` - Update device
- `GET /api/devices/{id}` - Get device by ID
- `GET /api/devices` - List all devices

### Metrics
- `POST /api/metrics` - Record a metric reading
- `GET /api/metrics?deviceId=X&type=HEART_RATE&from=ISO&to=ISO` - Query metrics

### Alerts
- `GET /api/alerts?deviceId=X&severity=CRITICAL` - Get alerts
- `PUT /api/alerts/{id}/acknowledge` - Acknowledge an alert

### Dashboards
- `POST /api/dashboards` - Create a dashboard
- `GET /api/dashboards/{id}` - Get dashboard by ID
- `GET /api/dashboards` - List all dashboards

## Kafka Topics

- `raw-metrics` - Incoming raw metric events
- `aggregated-metrics` - Windowed aggregations
- `alerts` - Generated alert events
- `device-events` - Device lifecycle events
- `enriched-metrics` - Fully processed metrics

## Health Check

```
GET /actuator/health
```
