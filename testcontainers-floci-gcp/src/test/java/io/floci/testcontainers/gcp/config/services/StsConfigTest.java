package io.floci.testcontainers.gcp.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.core.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class StsConfigTest {

    @Test
    void shouldApplyDefaultStsConfig() {
        StsConfig config = StsConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.isAllowPrivateOidcDiscovery()).isFalse();
    }

    @Test
    void shouldApplyCustomStsConfig() {
        StsConfig config = StsConfig.builder()
                .enabled(false)
                .allowPrivateOidcDiscovery(true)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.isAllowPrivateOidcDiscovery()).isTrue();
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        StsConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_GCP_SERVICES_STS_ENABLED", "true")
                .containsEntry("FLOCI_GCP_SERVICES_STS_ALLOW_PRIVATE_OIDC_DISCOVERY", "false");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        StsConfig.builder()
                .allowPrivateOidcDiscovery(true)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_GCP_SERVICES_STS_ENABLED", "true")
                .containsEntry("FLOCI_GCP_SERVICES_STS_ALLOW_PRIVATE_OIDC_DISCOVERY", "true");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        StsConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_GCP_SERVICES_STS_ENABLED", "false")
                .doesNotContainKey("FLOCI_GCP_SERVICES_STS_ALLOW_PRIVATE_OIDC_DISCOVERY");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        StsConfig config = StsConfig.builder()
                .enabled(false)
                .allowPrivateOidcDiscovery(true)
                .build();
        StsConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.isAllowPrivateOidcDiscovery()).isTrue();
    }
}
