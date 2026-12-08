package io.floci.testcontainers.oci.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.core.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class ArtifactsConfigTest {

    @Test
    void shouldApplyDefaultArtifactsConfig() {
        ArtifactsConfig config = ArtifactsConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.isMock()).isFalse();
        assertThat(config.getRegistryImage()).isEqualTo("registry:2");
        assertThat(config.getRegistryBasePort()).isEqualTo(5200);
        assertThat(config.getRegistryPortsCount()).isEqualTo(10);
        assertThat(config.getRegistryMaxPort()).isEqualTo(5209);
    }

    @Test
    void shouldApplyCustomArtifactsConfig() {
        ArtifactsConfig config = ArtifactsConfig.builder()
                .enabled(false)
                .mock(true)
                .registryImage("registry:2.8")
                .registryPortRange(25200, 5)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.isMock()).isTrue();
        assertThat(config.getRegistryImage()).isEqualTo("registry:2.8");
        assertThat(config.getRegistryBasePort()).isEqualTo(25200);
        assertThat(config.getRegistryPortsCount()).isEqualTo(5);
        assertThat(config.getRegistryMaxPort()).isEqualTo(25204);
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        ArtifactsConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_ARTIFACTS_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_ARTIFACTS_MOCK", "false")
                .containsEntry("FLOCI_OCI_SERVICES_ARTIFACTS_REGISTRY_IMAGE", "registry:2")
                .containsEntry("FLOCI_OCI_SERVICES_ARTIFACTS_REGISTRY_BASE_PORT", "5200")
                .containsEntry("FLOCI_OCI_SERVICES_ARTIFACTS_REGISTRY_MAX_PORT", "5209");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        ArtifactsConfig.builder()
                .mock(true)
                .registryImage("registry:2.8")
                .registryPortRange(25200, 5)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_ARTIFACTS_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_ARTIFACTS_MOCK", "true")
                .containsEntry("FLOCI_OCI_SERVICES_ARTIFACTS_REGISTRY_IMAGE", "registry:2.8")
                .containsEntry("FLOCI_OCI_SERVICES_ARTIFACTS_REGISTRY_BASE_PORT", "25200")
                .containsEntry("FLOCI_OCI_SERVICES_ARTIFACTS_REGISTRY_MAX_PORT", "25204");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        ArtifactsConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_ARTIFACTS_ENABLED", "false")
                .doesNotContainKey("FLOCI_OCI_SERVICES_ARTIFACTS_MOCK")
                .doesNotContainKey("FLOCI_OCI_SERVICES_ARTIFACTS_REGISTRY_IMAGE")
                .doesNotContainKey("FLOCI_OCI_SERVICES_ARTIFACTS_REGISTRY_BASE_PORT")
                .doesNotContainKey("FLOCI_OCI_SERVICES_ARTIFACTS_REGISTRY_MAX_PORT");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        ArtifactsConfig config = ArtifactsConfig.builder()
                .enabled(false)
                .mock(true)
                .registryImage("registry:2.8")
                .registryPortRange(25200, 5)
                .build();
        ArtifactsConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.isMock()).isTrue();
        assertThat(copy.getRegistryImage()).isEqualTo("registry:2.8");
        assertThat(copy.getRegistryBasePort()).isEqualTo(25200);
        assertThat(copy.getRegistryPortsCount()).isEqualTo(5);
        assertThat(copy.getRegistryMaxPort()).isEqualTo(25204);
    }

    @Test
    void shouldRequireDockerSocketWhileEnabledAndNotMocked() {
        assertThat(ArtifactsConfig.builder().mock(false).build().requiresDockerSocket()).isTrue();
        assertThat(ArtifactsConfig.builder().mock(true).build().requiresDockerSocket()).isFalse();
        assertThat(ArtifactsConfig.builder().enabled(false).mock(false).build().requiresDockerSocket()).isFalse();
    }
}
