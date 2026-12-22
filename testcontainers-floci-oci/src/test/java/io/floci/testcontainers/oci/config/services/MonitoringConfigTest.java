package io.floci.testcontainers.oci.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.core.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class MonitoringConfigTest {

    @Test
    void shouldApplyDefaultMonitoringConfig() {
        MonitoringConfig config = MonitoringConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.getAlarmEvaluationIntervalSeconds()).isEqualTo(60);
    }

    @Test
    void shouldApplyCustomMonitoringConfig() {
        MonitoringConfig config = MonitoringConfig.builder()
                .enabled(false)
                .alarmEvaluationIntervalSeconds(5)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.getAlarmEvaluationIntervalSeconds()).isEqualTo(5);
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        MonitoringConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_MONITORING_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_MONITORING_ALARM_EVALUATION_INTERVAL_SECONDS", "60");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        MonitoringConfig.builder()
                .alarmEvaluationIntervalSeconds(5)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_MONITORING_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_MONITORING_ALARM_EVALUATION_INTERVAL_SECONDS", "5");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        MonitoringConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_MONITORING_ENABLED", "false")
                .doesNotContainKey("FLOCI_OCI_SERVICES_MONITORING_ALARM_EVALUATION_INTERVAL_SECONDS");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        MonitoringConfig config = MonitoringConfig.builder()
                .enabled(false)
                .alarmEvaluationIntervalSeconds(5)
                .build();
        MonitoringConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.getAlarmEvaluationIntervalSeconds()).isEqualTo(5);
    }
}
