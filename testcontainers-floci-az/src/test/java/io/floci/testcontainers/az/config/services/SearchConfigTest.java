package io.floci.testcontainers.az.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.core.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class SearchConfigTest {

    @Test
    void shouldApplyDefaultSearchConfig() {
        SearchConfig config = SearchConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.isEngineEnabled()).isTrue();
        assertThat(config.getEngineImage()).isEqualTo("solr:10.1.0-slim");
        assertThat(config.getEngineHeap()).isEqualTo("256m");
        assertThat(config.getEngineStartTimeoutSeconds()).isEqualTo(120);
    }

    @Test
    void shouldApplyCustomSearchConfig() {
        SearchConfig config = SearchConfig.builder()
                .enabled(false)
                .engineEnabled(false)
                .engineImage("solr:9.8.1-slim")
                .engineHeap("512m")
                .engineStartTimeoutSeconds(300)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.isEngineEnabled()).isFalse();
        assertThat(config.getEngineImage()).isEqualTo("solr:9.8.1-slim");
        assertThat(config.getEngineHeap()).isEqualTo("512m");
        assertThat(config.getEngineStartTimeoutSeconds()).isEqualTo(300);
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        SearchConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_AZ_SERVICES_SEARCH_ENABLED", "true")
                .containsEntry("FLOCI_AZ_SERVICES_SEARCH_ENGINE_ENABLED", "true")
                .containsEntry("FLOCI_AZ_SERVICES_SEARCH_ENGINE_IMAGE", "solr:10.1.0-slim")
                .containsEntry("FLOCI_AZ_SERVICES_SEARCH_ENGINE_HEAP", "256m")
                .containsEntry("FLOCI_AZ_SERVICES_SEARCH_ENGINE_START_TIMEOUT_SECONDS", "120");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        SearchConfig.builder()
                .engineEnabled(false)
                .engineImage("solr:9.8.1-slim")
                .engineHeap("512m")
                .engineStartTimeoutSeconds(300)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_AZ_SERVICES_SEARCH_ENABLED", "true")
                .containsEntry("FLOCI_AZ_SERVICES_SEARCH_ENGINE_ENABLED", "false")
                .containsEntry("FLOCI_AZ_SERVICES_SEARCH_ENGINE_IMAGE", "solr:9.8.1-slim")
                .containsEntry("FLOCI_AZ_SERVICES_SEARCH_ENGINE_HEAP", "512m")
                .containsEntry("FLOCI_AZ_SERVICES_SEARCH_ENGINE_START_TIMEOUT_SECONDS", "300");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        SearchConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_AZ_SERVICES_SEARCH_ENABLED", "false")
                .doesNotContainKey("FLOCI_AZ_SERVICES_SEARCH_ENGINE_ENABLED")
                .doesNotContainKey("FLOCI_AZ_SERVICES_SEARCH_ENGINE_IMAGE")
                .doesNotContainKey("FLOCI_AZ_SERVICES_SEARCH_ENGINE_HEAP")
                .doesNotContainKey("FLOCI_AZ_SERVICES_SEARCH_ENGINE_START_TIMEOUT_SECONDS");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        SearchConfig config = SearchConfig.builder()
                .enabled(false)
                .engineEnabled(false)
                .engineImage("solr:9.8.1-slim")
                .engineHeap("512m")
                .engineStartTimeoutSeconds(300)
                .build();
        SearchConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.isEngineEnabled()).isFalse();
        assertThat(copy.getEngineImage()).isEqualTo("solr:9.8.1-slim");
        assertThat(copy.getEngineHeap()).isEqualTo("512m");
        assertThat(copy.getEngineStartTimeoutSeconds()).isEqualTo(300);
    }

    @Test
    void shouldRequireDockerSocketWhileEnabledWithEngine() {
        assertThat(SearchConfig.builder().build().requiresDockerSocket()).isTrue();
        assertThat(SearchConfig.builder().engineEnabled(false).build().requiresDockerSocket()).isFalse();
        assertThat(SearchConfig.builder().enabled(false).build().requiresDockerSocket()).isFalse();
    }
}
