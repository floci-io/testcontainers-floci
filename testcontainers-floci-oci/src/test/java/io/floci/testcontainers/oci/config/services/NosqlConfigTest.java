package io.floci.testcontainers.oci.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.core.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class NosqlConfigTest {

    @Test
    void shouldApplyDefaultNosqlConfig() {
        NosqlConfig config = NosqlConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.getTtlSweepIntervalSeconds()).isEqualTo(60);
    }

    @Test
    void shouldApplyCustomNosqlConfig() {
        NosqlConfig config = NosqlConfig.builder()
                .enabled(false)
                .ttlSweepIntervalSeconds(5)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.getTtlSweepIntervalSeconds()).isEqualTo(5);
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        NosqlConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_NOSQL_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_NOSQL_TTL_SWEEP_INTERVAL_SECONDS", "60");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        NosqlConfig.builder()
                .ttlSweepIntervalSeconds(5)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_NOSQL_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_NOSQL_TTL_SWEEP_INTERVAL_SECONDS", "5");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        NosqlConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_NOSQL_ENABLED", "false")
                .doesNotContainKey("FLOCI_OCI_SERVICES_NOSQL_TTL_SWEEP_INTERVAL_SECONDS");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        NosqlConfig config = NosqlConfig.builder()
                .enabled(false)
                .ttlSweepIntervalSeconds(5)
                .build();
        NosqlConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.getTtlSweepIntervalSeconds()).isEqualTo(5);
    }
}
