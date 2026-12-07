package io.floci.testcontainers.oci.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.core.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class ContainerInstancesConfigTest {

    @Test
    void shouldApplyDefaultContainerInstancesConfig() {
        ContainerInstancesConfig config = ContainerInstancesConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.isMock()).isFalse();
        assertThat(config.getPauseImage()).isEqualTo("registry.k8s.io/pause:3.10");
    }

    @Test
    void shouldApplyCustomContainerInstancesConfig() {
        ContainerInstancesConfig config = ContainerInstancesConfig.builder()
                .enabled(false)
                .mock(true)
                .pauseImage("registry.k8s.io/pause:3.9")
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.isMock()).isTrue();
        assertThat(config.getPauseImage()).isEqualTo("registry.k8s.io/pause:3.9");
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        ContainerInstancesConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_CONTAINERINSTANCES_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_CONTAINERINSTANCES_MOCK", "false")
                .containsEntry("FLOCI_OCI_SERVICES_CONTAINERINSTANCES_PAUSE_IMAGE", "registry.k8s.io/pause:3.10");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        ContainerInstancesConfig.builder()
                .mock(true)
                .pauseImage("registry.k8s.io/pause:3.9")
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_CONTAINERINSTANCES_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_CONTAINERINSTANCES_MOCK", "true")
                .containsEntry("FLOCI_OCI_SERVICES_CONTAINERINSTANCES_PAUSE_IMAGE", "registry.k8s.io/pause:3.9");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        ContainerInstancesConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_CONTAINERINSTANCES_ENABLED", "false")
                .doesNotContainKey("FLOCI_OCI_SERVICES_CONTAINERINSTANCES_MOCK")
                .doesNotContainKey("FLOCI_OCI_SERVICES_CONTAINERINSTANCES_PAUSE_IMAGE");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        ContainerInstancesConfig config = ContainerInstancesConfig.builder()
                .enabled(false)
                .mock(true)
                .pauseImage("registry.k8s.io/pause:3.9")
                .build();
        ContainerInstancesConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.isMock()).isTrue();
        assertThat(copy.getPauseImage()).isEqualTo("registry.k8s.io/pause:3.9");
    }

    @Test
    void shouldRequireDockerSocketWhileEnabledAndNotMocked() {
        assertThat(ContainerInstancesConfig.builder().mock(false).build().requiresDockerSocket()).isTrue();
        assertThat(ContainerInstancesConfig.builder().mock(true).build().requiresDockerSocket()).isFalse();
        assertThat(ContainerInstancesConfig.builder().enabled(false).mock(false).build().requiresDockerSocket()).isFalse();
    }
}
