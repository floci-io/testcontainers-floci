package io.floci.testcontainers.oci.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.core.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class LoadBalancerConfigTest {

    @Test
    void shouldApplyDefaultLoadBalancerConfig() {
        LoadBalancerConfig config = LoadBalancerConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
    }

    @Test
    void shouldApplyCustomLoadBalancerConfig() {
        LoadBalancerConfig config = LoadBalancerConfig.builder()
                .enabled(false)
                .build();
        assertThat(config.isEnabled()).isFalse();
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        LoadBalancerConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_LOADBALANCER_ENABLED", "true");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        LoadBalancerConfig.builder()
                .enabled(true)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_LOADBALANCER_ENABLED", "true");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        LoadBalancerConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_LOADBALANCER_ENABLED", "false");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        LoadBalancerConfig config = LoadBalancerConfig.builder()
                .enabled(false)
                .build();
        LoadBalancerConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
    }
}
