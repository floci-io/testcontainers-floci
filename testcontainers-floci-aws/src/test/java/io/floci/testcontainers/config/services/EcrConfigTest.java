package io.floci.testcontainers.config.services;

import io.floci.testcontainers.FlociContainer;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class EcrConfigTest {

    @Test
    void shouldApplyDefaultEcrConfig() {
        EcrConfig config = EcrConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.getRegistryImage()).isEqualTo("registry:2");
        assertThat(config.getRegistryContainerName()).isEqualTo("floci-ecr-registry");
        assertThat(config.getRegistryBasePort()).isEqualTo(5100);
        assertThat(config.getRegistryMaxPort()).isEqualTo(5109);
        assertThat(config.getRegistryPortsCount()).isEqualTo(10);
        assertThat(config.isTlsEnabled()).isFalse();
        assertThat(config.getUriStyle()).isEqualTo("hostname");
        assertThat(config.getDockerNetwork()).isNull();
        assertThat(config.isTlsUri()).isFalse();
        assertThat(config.isPreferLocalImages()).isTrue();
        assertThat(config.isLifecycleSweepEnabled()).isTrue();
        assertThat(config.getLifecycleSweepIntervalSeconds()).isEqualTo(60L);
    }

    @Test
    void shouldApplyCustomEcrConfig() {
        EcrConfig config = EcrConfig.builder()
                .enabled(false)
                .registryImage("registry:3")
                .registryContainerName("my-registry")
                .registryPortRange(6000, 50)
                .tlsEnabled(true)
                .uriStyle("path")
                .dockerNetwork("my-ecr-network")
                .tlsUri(true)
                .preferLocalImages(false)
                .lifecycleSweepEnabled(false)
                .lifecycleSweepIntervalSeconds(300L)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.getRegistryImage()).isEqualTo("registry:3");
        assertThat(config.getRegistryContainerName()).isEqualTo("my-registry");
        assertThat(config.getRegistryBasePort()).isEqualTo(6000);
        assertThat(config.getRegistryMaxPort()).isEqualTo(6049);
        assertThat(config.getRegistryPortsCount()).isEqualTo(50);
        assertThat(config.isTlsEnabled()).isTrue();
        assertThat(config.getUriStyle()).isEqualTo("path");
        assertThat(config.getDockerNetwork()).isEqualTo("my-ecr-network");
        assertThat(config.isTlsUri()).isTrue();
        assertThat(config.isPreferLocalImages()).isFalse();
        assertThat(config.isLifecycleSweepEnabled()).isFalse();
        assertThat(config.getLifecycleSweepIntervalSeconds()).isEqualTo(300L);
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        EcrConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_ECR_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_ECR_REGISTRY_IMAGE", "registry:2")
                .containsEntry("FLOCI_SERVICES_ECR_REGISTRY_CONTAINER_NAME", "floci-ecr-registry")
                .containsEntry("FLOCI_SERVICES_ECR_REGISTRY_BASE_PORT", "5100")
                .containsEntry("FLOCI_SERVICES_ECR_REGISTRY_MAX_PORT", "5109")
                .containsEntry("FLOCI_SERVICES_ECR_TLS_ENABLED", "false")
                .containsEntry("FLOCI_SERVICES_ECR_URI_STYLE", "hostname")
                .containsEntry("FLOCI_SERVICES_ECR_KEEP_RUNNING_ON_SHUTDOWN", "false")
                .doesNotContainKey("FLOCI_SERVICES_ECR_DOCKER_NETWORK")
                .containsEntry("FLOCI_SERVICES_ECR_TLS_URI", "false")
                .containsEntry("FLOCI_SERVICES_ECR_PREFER_LOCAL_IMAGES", "true")
                .containsEntry("FLOCI_SERVICES_ECR_LIFECYCLE_SWEEP_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_ECR_LIFECYCLE_SWEEP_INTERVAL_SECONDS", "60");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        EcrConfig.builder()
                .enabled(true)
                .registryImage("registry:3")
                .registryContainerName("my-registry")
                .registryPortRange(6000, 50)
                .tlsEnabled(true)
                .uriStyle("path")
                .dockerNetwork("my-ecr-network")
                .tlsUri(true)
                .preferLocalImages(false)
                .lifecycleSweepEnabled(false)
                .lifecycleSweepIntervalSeconds(300L)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_ECR_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_ECR_REGISTRY_IMAGE", "registry:3")
                .containsEntry("FLOCI_SERVICES_ECR_REGISTRY_CONTAINER_NAME", "my-registry")
                .containsEntry("FLOCI_SERVICES_ECR_REGISTRY_BASE_PORT", "6000")
                .containsEntry("FLOCI_SERVICES_ECR_REGISTRY_MAX_PORT", "6049")
                .containsEntry("FLOCI_SERVICES_ECR_TLS_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_ECR_URI_STYLE", "path")
                .containsEntry("FLOCI_SERVICES_ECR_KEEP_RUNNING_ON_SHUTDOWN", "false")
                .containsEntry("FLOCI_SERVICES_ECR_DOCKER_NETWORK", "my-ecr-network")
                .containsEntry("FLOCI_SERVICES_ECR_TLS_URI", "true")
                .containsEntry("FLOCI_SERVICES_ECR_PREFER_LOCAL_IMAGES", "false")
                .containsEntry("FLOCI_SERVICES_ECR_LIFECYCLE_SWEEP_ENABLED", "false")
                .containsEntry("FLOCI_SERVICES_ECR_LIFECYCLE_SWEEP_INTERVAL_SECONDS", "300");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        EcrConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_ECR_ENABLED", "false")
                .doesNotContainKey("FLOCI_SERVICES_ECR_REGISTRY_IMAGE")
                .doesNotContainKey("FLOCI_SERVICES_ECR_REGISTRY_CONTAINER_NAME")
                .doesNotContainKey("FLOCI_SERVICES_ECR_REGISTRY_BASE_PORT")
                .doesNotContainKey("FLOCI_SERVICES_ECR_REGISTRY_MAX_PORT")
                .doesNotContainKey("FLOCI_SERVICES_ECR_TLS_ENABLED")
                .doesNotContainKey("FLOCI_SERVICES_ECR_URI_STYLE")
                .doesNotContainKey("FLOCI_SERVICES_ECR_KEEP_RUNNING_ON_SHUTDOWN")
                .doesNotContainKey("FLOCI_SERVICES_ECR_DOCKER_NETWORK")
                .doesNotContainKey("FLOCI_SERVICES_ECR_TLS_URI")
                .doesNotContainKey("FLOCI_SERVICES_ECR_PREFER_LOCAL_IMAGES")
                .doesNotContainKey("FLOCI_SERVICES_ECR_LIFECYCLE_SWEEP_ENABLED")
                .doesNotContainKey("FLOCI_SERVICES_ECR_LIFECYCLE_SWEEP_INTERVAL_SECONDS");
    }

    @Test
    void shouldNotExposeEcrPortsWhenDisabled() {
        try (FlociContainer container = new FlociContainer()) {
            container.withEcrConfig(c -> c.enabled(false).registryPortRange(6000, 50));

            var env = container.getEnvMap();
            assertThat(env).containsEntry("FLOCI_SERVICES_ECR_ENABLED", "false");
            assertThat(container.getExposedPorts()).doesNotContain(6000);
        }
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        EcrConfig config = EcrConfig.builder()
                .enabled(false)
                .registryImage("registry:3")
                .registryContainerName("test-registry")
                .registryPortRange(5200, 5)
                .tlsEnabled(true)
                .uriStyle("ip")
                .dockerNetwork("test-network")
                .tlsUri(true)
                .preferLocalImages(false)
                .lifecycleSweepEnabled(false)
                .lifecycleSweepIntervalSeconds(300L)
                .build();
        EcrConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.getRegistryImage()).isEqualTo("registry:3");
        assertThat(copy.getRegistryContainerName()).isEqualTo("test-registry");
        assertThat(copy.getRegistryBasePort()).isEqualTo(5200);
        assertThat(copy.getRegistryPortsCount()).isEqualTo(5);
        assertThat(copy.isTlsEnabled()).isTrue();
        assertThat(copy.getUriStyle()).isEqualTo("ip");
        assertThat(copy.getDockerNetwork()).isEqualTo("test-network");
        assertThat(copy.isTlsUri()).isTrue();
        assertThat(copy.isPreferLocalImages()).isFalse();
        assertThat(copy.isLifecycleSweepEnabled()).isFalse();
        assertThat(copy.getLifecycleSweepIntervalSeconds()).isEqualTo(300L);
    }

    @Test
    void shouldRequireDockerSocketWhenEnabled() {
        assertThat(EcrConfig.builder().build().requiresDockerSocket()).isTrue();
        assertThat(EcrConfig.builder().enabled(false).build().requiresDockerSocket()).isFalse();
    }

}
