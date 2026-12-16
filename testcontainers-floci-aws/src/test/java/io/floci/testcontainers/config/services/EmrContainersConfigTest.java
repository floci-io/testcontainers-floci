package io.floci.testcontainers.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class EmrContainersConfigTest {

    @Test
    void shouldApplyDefaultEmrContainersConfig() {
        EmrContainersConfig config = EmrContainersConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.getJobRunDurationSeconds()).isEqualTo(0);
        assertThat(config.getRunnerMode()).isEqualTo("immediate");
        assertThat(config.getDockerNetwork()).isEmpty();
        assertThat(config.getImageTemplate()).isEmpty();
        assertThat(config.getGatewayImageTemplate()).isEmpty();
        assertThat(config.isReconcileContainersOnStartup()).isTrue();
    }

    @Test
    void shouldApplyCustomEmrContainersConfig() {
        EmrContainersConfig config = EmrContainersConfig.builder()
                .enabled(false)
                .jobRunDurationSeconds(5)
                .runnerMode("docker")
                .dockerNetwork("my-emr-network")
                .imageTemplate("registry.internal/emr-on-eks/spark/%s")
                .gatewayImageTemplate("registry.internal/emr-on-eks/notebook-spark/%s")
                .reconcileContainersOnStartup(false)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.getJobRunDurationSeconds()).isEqualTo(5);
        assertThat(config.getRunnerMode()).isEqualTo("docker");
        assertThat(config.getDockerNetwork()).contains("my-emr-network");
        assertThat(config.getImageTemplate()).contains("registry.internal/emr-on-eks/spark/%s");
        assertThat(config.getGatewayImageTemplate()).contains("registry.internal/emr-on-eks/notebook-spark/%s");
        assertThat(config.isReconcileContainersOnStartup()).isFalse();
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        EmrContainersConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap()).containsEntry("FLOCI_SERVICES_EMRCONTAINERS_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_EMRCONTAINERS_JOB_RUN_DURATION_SECONDS", "0")
                .containsEntry("FLOCI_SERVICES_EMRCONTAINERS_RUNNER_MODE", "immediate")
                .doesNotContainKey("FLOCI_SERVICES_EMRCONTAINERS_DOCKER_NETWORK")
                .doesNotContainKey("FLOCI_SERVICES_EMRCONTAINERS_IMAGE_TEMPLATE")
                .doesNotContainKey("FLOCI_SERVICES_EMRCONTAINERS_GATEWAY_IMAGE_TEMPLATE")
                .containsEntry("FLOCI_SERVICES_EMRCONTAINERS_RECONCILE_CONTAINERS_ON_STARTUP", "true");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        EmrContainersConfig.builder()
                .jobRunDurationSeconds(5)
                .runnerMode("docker")
                .dockerNetwork("my-emr-network")
                .imageTemplate("registry.internal/emr-on-eks/spark/%s")
                .gatewayImageTemplate("registry.internal/emr-on-eks/notebook-spark/%s")
                .reconcileContainersOnStartup(false)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_EMRCONTAINERS_JOB_RUN_DURATION_SECONDS", "5")
                .containsEntry("FLOCI_SERVICES_EMRCONTAINERS_RUNNER_MODE", "docker")
                .containsEntry("FLOCI_SERVICES_EMRCONTAINERS_DOCKER_NETWORK", "my-emr-network")
                .containsEntry("FLOCI_SERVICES_EMRCONTAINERS_IMAGE_TEMPLATE", "registry.internal/emr-on-eks/spark/%s")
                .containsEntry("FLOCI_SERVICES_EMRCONTAINERS_GATEWAY_IMAGE_TEMPLATE", "registry.internal/emr-on-eks/notebook-spark/%s")
                .containsEntry("FLOCI_SERVICES_EMRCONTAINERS_RECONCILE_CONTAINERS_ON_STARTUP", "false");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        EmrContainersConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_EMRCONTAINERS_ENABLED", "false")
                .doesNotContainKey("FLOCI_SERVICES_EMRCONTAINERS_JOB_RUN_DURATION_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_EMRCONTAINERS_RUNNER_MODE")
                .doesNotContainKey("FLOCI_SERVICES_EMRCONTAINERS_DOCKER_NETWORK")
                .doesNotContainKey("FLOCI_SERVICES_EMRCONTAINERS_IMAGE_TEMPLATE")
                .doesNotContainKey("FLOCI_SERVICES_EMRCONTAINERS_GATEWAY_IMAGE_TEMPLATE")
                .doesNotContainKey("FLOCI_SERVICES_EMRCONTAINERS_RECONCILE_CONTAINERS_ON_STARTUP");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        EmrContainersConfig config = EmrContainersConfig.builder()
                .enabled(false)
                .jobRunDurationSeconds(5)
                .runnerMode("docker")
                .dockerNetwork("my-emr-network")
                .imageTemplate("registry.internal/emr-on-eks/spark/%s")
                .gatewayImageTemplate("registry.internal/emr-on-eks/notebook-spark/%s")
                .reconcileContainersOnStartup(false)
                .build();
        EmrContainersConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.getJobRunDurationSeconds()).isEqualTo(5);
        assertThat(copy.getRunnerMode()).isEqualTo("docker");
        assertThat(copy.getDockerNetwork()).contains("my-emr-network");
        assertThat(copy.getImageTemplate()).contains("registry.internal/emr-on-eks/spark/%s");
        assertThat(copy.getGatewayImageTemplate()).contains("registry.internal/emr-on-eks/notebook-spark/%s");
        assertThat(copy.isReconcileContainersOnStartup()).isFalse();
    }

    @Test
    void shouldRequireDockerSocketOnlyInDockerRunnerMode() {
        assertThat(EmrContainersConfig.builder().build().requiresDockerSocket()).isFalse();
        assertThat(EmrContainersConfig.builder().runnerMode("docker").build().requiresDockerSocket()).isTrue();
        assertThat(EmrContainersConfig.builder().runnerMode("docker").enabled(false).build().requiresDockerSocket()).isFalse();
    }

}
