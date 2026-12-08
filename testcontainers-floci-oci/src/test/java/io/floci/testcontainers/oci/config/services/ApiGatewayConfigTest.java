package io.floci.testcontainers.oci.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.core.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class ApiGatewayConfigTest {

    @Test
    void shouldApplyDefaultApiGatewayConfig() {
        ApiGatewayConfig config = ApiGatewayConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
    }

    @Test
    void shouldApplyCustomApiGatewayConfig() {
        ApiGatewayConfig config = ApiGatewayConfig.builder()
                .enabled(false)
                .build();
        assertThat(config.isEnabled()).isFalse();
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        ApiGatewayConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_APIGATEWAY_ENABLED", "true");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        ApiGatewayConfig.builder()
                .enabled(true)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_APIGATEWAY_ENABLED", "true");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        ApiGatewayConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_APIGATEWAY_ENABLED", "false");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        ApiGatewayConfig config = ApiGatewayConfig.builder()
                .enabled(false)
                .build();
        ApiGatewayConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
    }
}
