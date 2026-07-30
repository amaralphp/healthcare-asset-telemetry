package com.healthcaretelemetry.infrastructure.config;

import com.healthcaretelemetry.application.command.port.input.RegisterDeviceUseCase;
import com.healthcaretelemetry.application.command.port.input.RecordMetricUseCase;
import com.healthcaretelemetry.application.command.port.output.DeviceRepository;
import com.healthcaretelemetry.application.command.usecase.RegisterDeviceService;
import com.healthcaretelemetry.application.command.usecase.RecordMetricService;
import com.healthcaretelemetry.application.query.port.input.GetActiveAlertsQuery;
import com.healthcaretelemetry.application.query.port.input.GetDashboardQuery;
import com.healthcaretelemetry.application.query.port.input.GetDeviceMetricsQuery;
import com.healthcaretelemetry.application.query.port.output.AlertQueryRepository;
import com.healthcaretelemetry.application.query.port.output.DashboardQueryRepository;
import com.healthcaretelemetry.application.query.port.output.MetricQueryRepository;
import com.healthcaretelemetry.application.query.usecase.GetActiveAlertsService;
import com.healthcaretelemetry.application.query.usecase.GetDashboardService;
import com.healthcaretelemetry.application.query.usecase.GetDeviceMetricsService;
import com.healthcaretelemetry.domain.service.AlertEvaluator;
import com.healthcaretelemetry.domain.service.MetricAggregator;
import com.healthcaretelemetry.infrastructure.adapter.kafka.MetricEventProducer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainServiceConfig {

    @Bean
    public AlertEvaluator alertEvaluator() {
        return new AlertEvaluator();
    }

    @Bean
    public MetricAggregator metricAggregator() {
        return new MetricAggregator();
    }

    @Bean
    public RegisterDeviceUseCase registerDeviceUseCase(DeviceRepository deviceRepository) {
        return new RegisterDeviceService(deviceRepository);
    }

    @Bean
    public RecordMetricUseCase recordMetricUseCase(DeviceRepository deviceRepository, MetricEventProducer eventProducer) {
        return new RecordMetricService(deviceRepository, eventProducer);
    }

    @Bean
    public GetDeviceMetricsQuery getDeviceMetricsQuery(MetricQueryRepository metricRepository, MetricAggregator aggregator) {
        return new GetDeviceMetricsService(metricRepository, aggregator);
    }

    @Bean
    public GetActiveAlertsQuery getActiveAlertsQuery(AlertQueryRepository alertRepository) {
        return new GetActiveAlertsService(alertRepository);
    }

    @Bean
    public GetDashboardQuery getDashboardQuery(DashboardQueryRepository dashboardRepository,
                                                MetricQueryRepository metricRepository,
                                                MetricAggregator aggregator) {
        return new GetDashboardService(dashboardRepository, metricRepository, aggregator);
    }
}
