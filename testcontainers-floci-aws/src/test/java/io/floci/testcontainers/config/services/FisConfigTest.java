package io.floci.testcontainers.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class FisConfigTest {

    @Test
    void shouldApplyDefaultFisConfig() {
        FisConfig config = FisConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.isInjectApiAnyService()).isFalse();
    }

    @Test
    void shouldApplyCustomFisConfig() {
        FisConfig config = FisConfig.builder()
                .enabled(false)
                .injectApiAnyService(true)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.isInjectApiAnyService()).isTrue();
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        FisConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_FIS_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_FIS_INJECT_API_ANY_SERVICE", "false");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        FisConfig.builder()
                .injectApiAnyService(true)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_FIS_INJECT_API_ANY_SERVICE", "true");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        FisConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_FIS_ENABLED", "false")
                .doesNotContainKey("FLOCI_SERVICES_FIS_INJECT_API_ANY_SERVICE");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        FisConfig config = FisConfig.builder()
                .enabled(false)
                .injectApiAnyService(true)
                .build();
        FisConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.isInjectApiAnyService()).isTrue();
    }

}
