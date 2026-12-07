package io.floci.testcontainers.gcp.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.core.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class MonitoringConfigTest {

    @Test
    void shouldApplyDefaultMonitoringConfig() {
        MonitoringConfig config = MonitoringConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.isAlertingEnabled()).isTrue();
        assertThat(config.getEvaluationIntervalSeconds()).isEqualTo(30);
        assertThat(config.isUptimeChecksEnabled()).isTrue();
        assertThat(config.getUptimeTickIntervalSeconds()).isEqualTo(10);
    }

    @Test
    void shouldApplyCustomMonitoringConfig() {
        MonitoringConfig config = MonitoringConfig.builder()
                .enabled(false)
                .alertingEnabled(false)
                .evaluationIntervalSeconds(5)
                .uptimeChecksEnabled(false)
                .uptimeTickIntervalSeconds(2)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.isAlertingEnabled()).isFalse();
        assertThat(config.getEvaluationIntervalSeconds()).isEqualTo(5);
        assertThat(config.isUptimeChecksEnabled()).isFalse();
        assertThat(config.getUptimeTickIntervalSeconds()).isEqualTo(2);
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        MonitoringConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_GCP_SERVICES_MONITORING_ENABLED", "true")
                .containsEntry("FLOCI_GCP_SERVICES_MONITORING_ALERTING_ENABLED", "true")
                .containsEntry("FLOCI_GCP_SERVICES_MONITORING_EVALUATION_INTERVAL_SECONDS", "30")
                .containsEntry("FLOCI_GCP_SERVICES_MONITORING_UPTIME_CHECKS_ENABLED", "true")
                .containsEntry("FLOCI_GCP_SERVICES_MONITORING_UPTIME_TICK_INTERVAL_SECONDS", "10");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        MonitoringConfig.builder()
                .alertingEnabled(false)
                .evaluationIntervalSeconds(5)
                .uptimeChecksEnabled(false)
                .uptimeTickIntervalSeconds(2)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_GCP_SERVICES_MONITORING_ENABLED", "true")
                .containsEntry("FLOCI_GCP_SERVICES_MONITORING_ALERTING_ENABLED", "false")
                .containsEntry("FLOCI_GCP_SERVICES_MONITORING_EVALUATION_INTERVAL_SECONDS", "5")
                .containsEntry("FLOCI_GCP_SERVICES_MONITORING_UPTIME_CHECKS_ENABLED", "false")
                .containsEntry("FLOCI_GCP_SERVICES_MONITORING_UPTIME_TICK_INTERVAL_SECONDS", "2");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        MonitoringConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_GCP_SERVICES_MONITORING_ENABLED", "false")
                .doesNotContainKey("FLOCI_GCP_SERVICES_MONITORING_ALERTING_ENABLED")
                .doesNotContainKey("FLOCI_GCP_SERVICES_MONITORING_EVALUATION_INTERVAL_SECONDS")
                .doesNotContainKey("FLOCI_GCP_SERVICES_MONITORING_UPTIME_CHECKS_ENABLED")
                .doesNotContainKey("FLOCI_GCP_SERVICES_MONITORING_UPTIME_TICK_INTERVAL_SECONDS");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        MonitoringConfig config = MonitoringConfig.builder()
                .enabled(false)
                .alertingEnabled(false)
                .evaluationIntervalSeconds(5)
                .uptimeChecksEnabled(false)
                .uptimeTickIntervalSeconds(2)
                .build();
        MonitoringConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.isAlertingEnabled()).isFalse();
        assertThat(copy.getEvaluationIntervalSeconds()).isEqualTo(5);
        assertThat(copy.isUptimeChecksEnabled()).isFalse();
        assertThat(copy.getUptimeTickIntervalSeconds()).isEqualTo(2);
    }
}
