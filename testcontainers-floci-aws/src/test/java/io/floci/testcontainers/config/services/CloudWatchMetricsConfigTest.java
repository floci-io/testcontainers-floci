package io.floci.testcontainers.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class CloudWatchMetricsConfigTest {

    @Test
    void shouldApplyDefaultCloudWatchMetricsConfig() {
        CloudWatchMetricsConfig config = CloudWatchMetricsConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.getMaxStoredDatapoints()).isEqualTo(100000);
    }

    @Test
    void shouldApplyCustomCloudWatchMetricsConfig() {
        CloudWatchMetricsConfig config = CloudWatchMetricsConfig.builder()
                .enabled(false)
                .maxStoredDatapoints(5000)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.getMaxStoredDatapoints()).isEqualTo(5000);
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        CloudWatchMetricsConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_CLOUDWATCHMETRICS_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_CLOUDWATCHMETRICS_MAX_STORED_DATAPOINTS", "100000");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        CloudWatchMetricsConfig.builder()
                .maxStoredDatapoints(5000)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_CLOUDWATCHMETRICS_MAX_STORED_DATAPOINTS", "5000");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        CloudWatchMetricsConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_CLOUDWATCHMETRICS_ENABLED", "false")
                .doesNotContainKey("FLOCI_SERVICES_CLOUDWATCHMETRICS_MAX_STORED_DATAPOINTS");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        CloudWatchMetricsConfig config = CloudWatchMetricsConfig.builder()
                .enabled(false)
                .maxStoredDatapoints(5000)
                .build();
        CloudWatchMetricsConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.getMaxStoredDatapoints()).isEqualTo(5000);
    }

}
