package io.floci.testcontainers.oci.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.core.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class ObjectStorageConfigTest {

    @Test
    void shouldApplyDefaultObjectStorageConfig() {
        ObjectStorageConfig config = ObjectStorageConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.getLifecycleSweepIntervalSeconds()).isEqualTo(60L);
    }

    @Test
    void shouldApplyCustomObjectStorageConfig() {
        ObjectStorageConfig config = ObjectStorageConfig.builder()
                .enabled(false)
                .lifecycleSweepIntervalSeconds(5)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.getLifecycleSweepIntervalSeconds()).isEqualTo(5L);
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        ObjectStorageConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_OBJECTSTORAGE_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_OBJECTSTORAGE_LIFECYCLE_SWEEP_INTERVAL_SECONDS", "60");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        ObjectStorageConfig.builder()
                .lifecycleSweepIntervalSeconds(5)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_OBJECTSTORAGE_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_OBJECTSTORAGE_LIFECYCLE_SWEEP_INTERVAL_SECONDS", "5");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        ObjectStorageConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_OBJECTSTORAGE_ENABLED", "false")
                .doesNotContainKey("FLOCI_OCI_SERVICES_OBJECTSTORAGE_LIFECYCLE_SWEEP_INTERVAL_SECONDS");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        ObjectStorageConfig config = ObjectStorageConfig.builder()
                .enabled(false)
                .lifecycleSweepIntervalSeconds(5)
                .build();
        ObjectStorageConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.getLifecycleSweepIntervalSeconds()).isEqualTo(5L);
    }
}
