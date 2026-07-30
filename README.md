# Healthcare Asset Telemetry

![Java 21](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen?logo=spring)
![Kafka Streams](https://img.shields.io/badge/Kafka%20Streams-3.6-blue?logo=apachekafka)
![MongoDB](https://img.shields.io/badge/MongoDB-7.0-green?logo=mongodb)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker)
![JaCoCo](https://img.shields.io/badge/Cobertura-80%25-yellowgreen)
![Micrometer](https://img.shields.io/badge/Micrometer-1.13-brightgreen)
![Prometheus](https://img.shields.io/badge/Prometheus-2.53-E6522C)
![OpenTelemetry](https://img.shields.io/badge/OpenTelemetry-1.37-4A154B?logo=opentelemetry)

**Sistema de telemetria de ativos hospitalares em tempo real.** Processa métricas de dispositivos médicos usando Kafka Streams para agregação contínua, avaliação de alertas e enriquecimento de dados — tudo com Clean Architecture e padrão CQRS.

---

## Sumário

- [Visão Geral](#visão-geral)
- [Arquitetura](#arquitetura)
- [Funcionalidades](#funcionalidades)
- [Stack Tecnológica](#stack-tecnológica)
- [Pré-requisitos](#pré-requisitos)
- [Início Rápido](#início-rápido)
- [Endpoints da API](#endpoints-da-api)
- [Tópicos Kafka](#tópicos-kafka)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Testes](#testes)
- [Monitoramento](#monitoramento)
- [Variáveis de Ambiente](#variáveis-de-ambiente)
- [Contribuição](#contribuição)
- [Licença](#licença)

---

## Visão Geral

Em ambientes hospitalares, dispositivos médicos geram milhares de leituras por minuto — frequência cardíaca, pressão arterial, temperatura, saturação de O₂. Este sistema consome esses dados em tempo real via Kafka, aplica transformações com Kafka Streams (agregação em janelas, detecção de anormalidades, geração de alertas) e disponibiliza métricas enriquecidas via API REST com separação CQRS.

### Casos de Uso

- Monitoramento contínuo de sinais vitais de pacientes
- Detecção precoce de deterioração clínica
- Dashboards em tempo real para UTIs e enfermarias
- Auditoria de eventos de dispositivos médicos
- Alertas automatizados para equipe de plantão

---

## Arquitetura

```
┌──────────────────────────────────────────────────────────────┐
│                     REST Controllers                          │
├──────────────────────────────────────────────────────────────┤
│                    Application Layer (CQRS)                    │
│  ┌──────────────────────┐   ┌──────────────────────────────┐  │
│  │    Command Side      │   │        Query Side             │  │
│  │  (RegisterDevice,   │   │  (GetMetrics, GetAlerts,     │  │
│   │   RecordMetric)     │   │   GetDashboard)               │  │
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

### Fluxo de Dados

1. Dispositivos enviam leituras → `POST /api/metrics`
2. Comandos são persistidos no Kafka (`raw-metrics`)
3. Kafka Streams processa: agrega em janelas de 1min/5min/15min
4. Regras de alerta avaliam cada agregação
5. Métricas enriquecidas publicadas em `enriched-metrics`
6. Lado Query lê do MongoDB (read models atualizados via projeções)

---

## Funcionalidades

- **Processamento em Tempo Real** — Kafka Streams com agregação por janela deslizante
- **CQRS** — Separação total entre comandos (escrita) e consultas (leitura)
- **Alertas Inteligentes** — Avaliação contínua de regras por severidade (CRITICAL, WARNING, INFO)
- **Dashboards Customizáveis** — Agrupe dispositivos e métricas por unidade, leito ou tipo
- **Histórico de Métricas** — Consulta com filtros por dispositivo, tipo, período
- **Arquitetura Limpa** — Domínio isolado, infraestrutura plugável
- **Testcontainers** — Testes de integração com MongoDB e Kafka reais
- **Alta Cobertura** — 80%+ de cobertura de instruções com JaCoCo

---

## Stack Tecnológica

| Tecnologia | Versão | Propósito |
|------------|--------|-----------|
| Java | 21 | Records, Sealed Classes, Pattern Matching, Virtual Threads |
| Spring Boot | 3.3.5 | Web, Actuator, Validation |
| Apache Kafka | 3.6 | Barramento de eventos |
| Kafka Streams | 3.6 | Aggregação e processamento em tempo real |
| MongoDB | 7.0 | Persistência de write/read models |
| Testcontainers | 1.19.8 | Testes de integração |
| JaCoCo | 0.8.11 | Cobertura de código |
| Maven | 3.9+ | Build e dependências |
| Docker | Compose V2 | Infraestrutura local |
| Prometheus | 2.53 | Métricas e monitoramento |
| OpenTelemetry | 1.37 | Distributed tracing |
| Zipkin | 3.4 | Trace visualization |
| Jaeger | 1.60 | Trace visualization (OTLP) |

---

## Pré-requisitos

- **JDK 21+** — [Download](https://openjdk.org/projects/jdk/21/)
- **Docker & Docker Compose** — Para MongoDB, Zookeeper e Kafka
- **Maven 3.9+** — Gerenciamento de dependências

---

## Início Rápido

```bash
# 1. Clone o repositório
git clone https://github.com/amaralphp/healthcare-asset-telemetry.git
cd healthcare-asset-telemetry

# 2. Inicie a infraestrutura
docker compose up -d mongo zookeeper kafka

# 3. Build e execute
mvn clean package -DskipTests
java -jar target/healthcare-asset-telemetry-1.0.0.jar

# Ou tudo de uma vez com Docker
docker compose up --build
```

### Verifique se está funcionando

```bash
curl http://localhost:8080/actuator/health
# {"status":"UP"}
```

---

## Endpoints da API

### Dispositivos

| Método | Rota | Descrição |
|--------|------|-----------|
| `POST` | `/api/devices` | Registrar novo dispositivo médico |
| `PUT` | `/api/devices/{id}` | Atualizar cadastro do dispositivo |
| `GET` | `/api/devices/{id}` | Obter dispositivo por ID |
| `GET` | `/api/devices` | Listar todos os dispositivos |

### Métricas

| Método | Rota | Descrição |
|--------|------|-----------|
| `POST` | `/api/metrics` | Registrar leitura de métrica |
| `GET` | `/api/metrics?deviceId=X&type=HEART_RATE&from=ISO&to=ISO` | Consultar métricas |

### Alertas

| Método | Rota | Descrição |
|--------|------|-----------|
| `GET` | `/api/alerts?deviceId=X&severity=CRITICAL` | Obter alertas |
| `PUT` | `/api/alerts/{id}/acknowledge` | Reconhecer alerta |

### Dashboards

| Método | Rota | Descrição |
|--------|------|-----------|
| `POST` | `/api/dashboards` | Criar dashboard |
| `GET` | `/api/dashboards/{id}` | Obter dashboard por ID |
| `GET` | `/api/dashboards` | Listar todos os dashboards |

---

## Tópicos Kafka

| Tópico | Descrição |
|--------|-----------|
| `raw-metrics` | Leituras brutas recebidas dos dispositivos |
| `aggregated-metrics` | Métricas agregadas por janela de tempo |
| `alerts` | Alertas gerados pelo Kafka Streams |
| `device-events` | Eventos do ciclo de vida do dispositivo |
| `enriched-metrics` | Métricas finais enriquecidas e processadas |

---

## Estrutura do Projeto

```
src/main/java/com/healthcare/
├── domain/
│   ├── entity/              # Entidades do domínio
│   │   ├── Device.java
│   │   ├── Metric.java
│   │   ├── Alert.java
│   │   └── Dashboard.java
│   └── service/             # Serviços de domínio
│       ├── AlertEvaluator.java
│       └── MetricAggregator.java
├── application/
│   ├── port/
│   │   ├── input/           # Ports de entrada (use cases)
│   │   │   ├── RegisterDeviceUseCase.java
│   │   │   ├── RecordMetricUseCase.java
│   │   │   └── GetMetricsUseCase.java
│   │   └── output/          # Ports de saída (repositories)
│   │       ├── DeviceRepository.java
│   │       ├── MetricRepository.java
│   │       └── AlertRepository.java
│   └── usecase/             # Implementação dos casos de uso
├── infrastructure/
│   ├── adapter/
│   │   ├── rest/            # Controllers REST
│   │   ├── kafka/           # Producers, Consumers, Streams
│   │   └── persistence/     # Implementações MongoDB
│   └── config/              # Beans e configurações
└── shared/                  # DTOs, enums, utils
```

---

## Testes

```bash
# Todos os testes
mvn test

# Com cobertura JaCoCo
mvn verify

# Relatório de cobertura
open target/site/jacoco/index.html
```

---

## Monitoramento

| Endpoint | Descrição |
|----------|-----------|
| `GET /actuator/health` | Health check (MongoDB, Kafka) |
| `GET /actuator/info` | Informações da aplicação |
| `GET /actuator/metrics` | Métricas Micrometer |
| `GET /actuator/prometheus` | Métricas no formato Prometheus |

---

## Variáveis de Ambiente

| Variável | Default | Descrição |
|----------|---------|-----------|
| `SPRING_DATA_MONGODB_URI` | `mongodb://localhost:27017/telemetry` | Conexão MongoDB |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Broker Kafka |
| `SERVER_PORT` | `8080` | Porta HTTP |

---

## Contribuição

1. Fork o projeto
2. Crie sua branch (`git checkout -b feature/nova-funcionalidade`)
3. Commit suas mudanças (`git commit -m 'Adiciona nova funcionalidade'`)
4. Push para a branch (`git push origin feature/nova-funcionalidade`)
5. Abra um Pull Request

---

## Licença

MIT
