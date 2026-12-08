package io.floci.testcontainers.oci.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.core.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class MysqlConfigTest {

    @Test
    void shouldApplyDefaultMysqlConfig() {
        MysqlConfig config = MysqlConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.isMock()).isFalse();
        assertThat(config.getImage()).isEqualTo("mysql:{version}");
        assertThat(config.getBasePort()).isEqualTo(13306);
        assertThat(config.getPortsCount()).isEqualTo(10);
        assertThat(config.getMaxPort()).isEqualTo(13315);
        assertThat(config.getReadyTimeoutSeconds()).isEqualTo(180);
    }

    @Test
    void shouldApplyCustomMysqlConfig() {
        MysqlConfig config = MysqlConfig.builder()
                .enabled(false)
                .mock(true)
                .image("mysql:{version}-oracle")
                .portRange(23306, 5)
                .readyTimeoutSeconds(60)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.isMock()).isTrue();
        assertThat(config.getImage()).isEqualTo("mysql:{version}-oracle");
        assertThat(config.getBasePort()).isEqualTo(23306);
        assertThat(config.getPortsCount()).isEqualTo(5);
        assertThat(config.getMaxPort()).isEqualTo(23310);
        assertThat(config.getReadyTimeoutSeconds()).isEqualTo(60);
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        MysqlConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_MYSQL_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_MYSQL_MOCK", "false")
                .containsEntry("FLOCI_OCI_SERVICES_MYSQL_IMAGE", "mysql:{version}")
                .containsEntry("FLOCI_OCI_SERVICES_MYSQL_BASE_PORT", "13306")
                .containsEntry("FLOCI_OCI_SERVICES_MYSQL_MAX_PORT", "13315")
                .containsEntry("FLOCI_OCI_SERVICES_MYSQL_READY_TIMEOUT_SECONDS", "180");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        MysqlConfig.builder()
                .mock(true)
                .image("mysql:{version}-oracle")
                .portRange(23306, 5)
                .readyTimeoutSeconds(60)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_MYSQL_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_MYSQL_MOCK", "true")
                .containsEntry("FLOCI_OCI_SERVICES_MYSQL_IMAGE", "mysql:{version}-oracle")
                .containsEntry("FLOCI_OCI_SERVICES_MYSQL_BASE_PORT", "23306")
                .containsEntry("FLOCI_OCI_SERVICES_MYSQL_MAX_PORT", "23310")
                .containsEntry("FLOCI_OCI_SERVICES_MYSQL_READY_TIMEOUT_SECONDS", "60");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        MysqlConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_MYSQL_ENABLED", "false")
                .doesNotContainKey("FLOCI_OCI_SERVICES_MYSQL_MOCK")
                .doesNotContainKey("FLOCI_OCI_SERVICES_MYSQL_IMAGE")
                .doesNotContainKey("FLOCI_OCI_SERVICES_MYSQL_BASE_PORT")
                .doesNotContainKey("FLOCI_OCI_SERVICES_MYSQL_MAX_PORT")
                .doesNotContainKey("FLOCI_OCI_SERVICES_MYSQL_READY_TIMEOUT_SECONDS");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        MysqlConfig config = MysqlConfig.builder()
                .enabled(false)
                .mock(true)
                .image("mysql:{version}-oracle")
                .portRange(23306, 5)
                .readyTimeoutSeconds(60)
                .build();
        MysqlConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.isMock()).isTrue();
        assertThat(copy.getImage()).isEqualTo("mysql:{version}-oracle");
        assertThat(copy.getBasePort()).isEqualTo(23306);
        assertThat(copy.getPortsCount()).isEqualTo(5);
        assertThat(copy.getMaxPort()).isEqualTo(23310);
        assertThat(copy.getReadyTimeoutSeconds()).isEqualTo(60);
    }

    @Test
    void shouldRequireDockerSocketWhileEnabledAndNotMocked() {
        assertThat(MysqlConfig.builder().mock(false).build().requiresDockerSocket()).isTrue();
        assertThat(MysqlConfig.builder().mock(true).build().requiresDockerSocket()).isFalse();
        assertThat(MysqlConfig.builder().enabled(false).mock(false).build().requiresDockerSocket()).isFalse();
    }
}
