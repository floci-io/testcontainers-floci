package io.floci.testcontainers.oci.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.core.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class DatabaseConfigTest {

    @Test
    void shouldApplyDefaultDatabaseConfig() {
        DatabaseConfig config = DatabaseConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.isMock()).isFalse();
        assertThat(config.getImage()).isEqualTo("container-registry.oracle.com/database/adb-free:latest-26ai");
        assertThat(config.getBasePort()).isEqualTo(11522);
        assertThat(config.getPortsCount()).isEqualTo(10);
        assertThat(config.getMaxPort()).isEqualTo(11531);
        assertThat(config.getReadyTimeoutSeconds()).isEqualTo(600);
    }

    @Test
    void shouldApplyCustomDatabaseConfig() {
        DatabaseConfig config = DatabaseConfig.builder()
                .enabled(false)
                .mock(true)
                .image("container-registry.oracle.com/database/adb-free:latest")
                .portRange(21522, 5)
                .readyTimeoutSeconds(300)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.isMock()).isTrue();
        assertThat(config.getImage()).isEqualTo("container-registry.oracle.com/database/adb-free:latest");
        assertThat(config.getBasePort()).isEqualTo(21522);
        assertThat(config.getPortsCount()).isEqualTo(5);
        assertThat(config.getMaxPort()).isEqualTo(21526);
        assertThat(config.getReadyTimeoutSeconds()).isEqualTo(300);
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        DatabaseConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_DATABASE_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_DATABASE_MOCK", "false")
                .containsEntry("FLOCI_OCI_SERVICES_DATABASE_IMAGE", "container-registry.oracle.com/database/adb-free:latest-26ai")
                .containsEntry("FLOCI_OCI_SERVICES_DATABASE_BASE_PORT", "11522")
                .containsEntry("FLOCI_OCI_SERVICES_DATABASE_MAX_PORT", "11531")
                .containsEntry("FLOCI_OCI_SERVICES_DATABASE_READY_TIMEOUT_SECONDS", "600");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        DatabaseConfig.builder()
                .mock(true)
                .image("container-registry.oracle.com/database/adb-free:latest")
                .portRange(21522, 5)
                .readyTimeoutSeconds(300)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_DATABASE_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_DATABASE_MOCK", "true")
                .containsEntry("FLOCI_OCI_SERVICES_DATABASE_IMAGE", "container-registry.oracle.com/database/adb-free:latest")
                .containsEntry("FLOCI_OCI_SERVICES_DATABASE_BASE_PORT", "21522")
                .containsEntry("FLOCI_OCI_SERVICES_DATABASE_MAX_PORT", "21526")
                .containsEntry("FLOCI_OCI_SERVICES_DATABASE_READY_TIMEOUT_SECONDS", "300");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        DatabaseConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_DATABASE_ENABLED", "false")
                .doesNotContainKey("FLOCI_OCI_SERVICES_DATABASE_MOCK")
                .doesNotContainKey("FLOCI_OCI_SERVICES_DATABASE_IMAGE")
                .doesNotContainKey("FLOCI_OCI_SERVICES_DATABASE_BASE_PORT")
                .doesNotContainKey("FLOCI_OCI_SERVICES_DATABASE_MAX_PORT")
                .doesNotContainKey("FLOCI_OCI_SERVICES_DATABASE_READY_TIMEOUT_SECONDS");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        DatabaseConfig config = DatabaseConfig.builder()
                .enabled(false)
                .mock(true)
                .image("container-registry.oracle.com/database/adb-free:latest")
                .portRange(21522, 5)
                .readyTimeoutSeconds(300)
                .build();
        DatabaseConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.isMock()).isTrue();
        assertThat(copy.getImage()).isEqualTo("container-registry.oracle.com/database/adb-free:latest");
        assertThat(copy.getBasePort()).isEqualTo(21522);
        assertThat(copy.getPortsCount()).isEqualTo(5);
        assertThat(copy.getMaxPort()).isEqualTo(21526);
        assertThat(copy.getReadyTimeoutSeconds()).isEqualTo(300);
    }

    @Test
    void shouldRequireDockerSocketWhileEnabledAndNotMocked() {
        assertThat(DatabaseConfig.builder().mock(false).build().requiresDockerSocket()).isTrue();
        assertThat(DatabaseConfig.builder().mock(true).build().requiresDockerSocket()).isFalse();
        assertThat(DatabaseConfig.builder().enabled(false).mock(false).build().requiresDockerSocket()).isFalse();
    }
}
