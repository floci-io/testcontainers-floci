package io.floci.testcontainers.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import java.util.List;

import static io.floci.testcontainers.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class EmrConfigTest {

    @Test
    void shouldApplyDefaultEmrConfig() {
        EmrConfig config = EmrConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.getDefaultReleaseLabel()).isEqualTo("emr-7.5.0");
        assertThat(config.getClusterStartupDelaySeconds()).isZero();
        assertThat(config.getStepDurationSeconds()).isEqualTo(0);
        assertThat(config.getClusterTerminationDelaySeconds()).isEqualTo(0);
        assertThat(config.getRunnerMode()).isEqualTo("immediate");
        assertThat(config.getDockerNetwork()).isEmpty();
        assertThat(config.getImageTemplate()).isEmpty();
        assertThat(config.getHiveImageTemplate()).isEmpty();
        assertThat(config.getYarnNodeMemoryMb()).isEqualTo(4096);
        assertThat(config.getYarnNodeVcores()).isEqualTo(4);
        assertThat(config.getYarnMaxWorkerNodes()).isEqualTo(4);
        assertThat(config.isPigEnabled()).isFalse();
        assertThat(config.getPigUrls()).isEqualTo(List.of("https://dlcdn.apache.org/pig/pig-0.18.0/pig-0.18.0.tar.gz", "https://archive.apache.org/dist/pig/pig-0.18.0/pig-0.18.0.tar.gz"));
        assertThat(config.getPigSha256()).isEqualTo("6845adb936a3c3bcc71451765953cae4103e410ba2f6c5a47cc9becade0a434a");
        assertThat(config.isTrinoEnabled()).isFalse();
        assertThat(config.getTrinoImage()).isEqualTo("trinodb/trino:%s");
        assertThat(config.getTrinoMemoryMb()).isEqualTo(2048);
        assertThat(config.isReconcileContainersOnStartup()).isTrue();
    }

    @Test
    void shouldApplyCustomEmrConfig() {
        EmrConfig config = EmrConfig.builder()
                .enabled(false)
                .defaultReleaseLabel("emr-7.8.0")
                .clusterStartupDelaySeconds(10)
                .stepDurationSeconds(5)
                .clusterTerminationDelaySeconds(6)
                .runnerMode("docker")
                .dockerNetwork("my-emr-network")
                .imageTemplate("registry.internal/emr-serverless/spark/%s:20250425")
                .hiveImageTemplate("registry.internal/emr-serverless/hive/%s:20250425")
                .yarnNodeMemoryMb(2048)
                .yarnNodeVcores(2)
                .yarnMaxWorkerNodes(1)
                .pigEnabled(true)
                .pigUrls(List.of("https://mirror.internal/pig-0.18.0.tar.gz"))
                .pigSha256("0000000000000000000000000000000000000000000000000000000000000000")
                .trinoEnabled(true)
                .trinoImage("registry.internal/trino:%s")
                .trinoMemoryMb(4096)
                .reconcileContainersOnStartup(false)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.getDefaultReleaseLabel()).isEqualTo("emr-7.8.0");
        assertThat(config.getClusterStartupDelaySeconds()).isEqualTo(10);
        assertThat(config.getStepDurationSeconds()).isEqualTo(5);
        assertThat(config.getClusterTerminationDelaySeconds()).isEqualTo(6);
        assertThat(config.getRunnerMode()).isEqualTo("docker");
        assertThat(config.getDockerNetwork()).contains("my-emr-network");
        assertThat(config.getImageTemplate()).contains("registry.internal/emr-serverless/spark/%s:20250425");
        assertThat(config.getHiveImageTemplate()).contains("registry.internal/emr-serverless/hive/%s:20250425");
        assertThat(config.getYarnNodeMemoryMb()).isEqualTo(2048);
        assertThat(config.getYarnNodeVcores()).isEqualTo(2);
        assertThat(config.getYarnMaxWorkerNodes()).isEqualTo(1);
        assertThat(config.isPigEnabled()).isTrue();
        assertThat(config.getPigUrls()).isEqualTo(List.of("https://mirror.internal/pig-0.18.0.tar.gz"));
        assertThat(config.getPigSha256()).isEqualTo("0000000000000000000000000000000000000000000000000000000000000000");
        assertThat(config.isTrinoEnabled()).isTrue();
        assertThat(config.getTrinoImage()).isEqualTo("registry.internal/trino:%s");
        assertThat(config.getTrinoMemoryMb()).isEqualTo(4096);
        assertThat(config.isReconcileContainersOnStartup()).isFalse();
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        EmrConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_EMR_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_EMR_DEFAULT_RELEASE_LABEL", "emr-7.5.0")
                .containsEntry("FLOCI_SERVICES_EMR_CLUSTER_STARTUP_DELAY_SECONDS", "0")
                .containsEntry("FLOCI_SERVICES_EMR_STEP_DURATION_SECONDS", "0")
                .containsEntry("FLOCI_SERVICES_EMR_CLUSTER_TERMINATION_DELAY_SECONDS", "0")
                .containsEntry("FLOCI_SERVICES_EMR_RUNNER_MODE", "immediate")
                .doesNotContainKey("FLOCI_SERVICES_EMR_DOCKER_NETWORK")
                .doesNotContainKey("FLOCI_SERVICES_EMR_IMAGE_TEMPLATE")
                .doesNotContainKey("FLOCI_SERVICES_EMR_HIVE_IMAGE_TEMPLATE")
                .containsEntry("FLOCI_SERVICES_EMR_YARN_NODE_MEMORY_MB", "4096")
                .containsEntry("FLOCI_SERVICES_EMR_YARN_NODE_VCORES", "4")
                .containsEntry("FLOCI_SERVICES_EMR_YARN_MAX_WORKER_NODES", "4")
                .containsEntry("FLOCI_SERVICES_EMR_PIG_ENABLED", "false")
                .containsEntry("FLOCI_SERVICES_EMR_PIG_URLS", "https://dlcdn.apache.org/pig/pig-0.18.0/pig-0.18.0.tar.gz,https://archive.apache.org/dist/pig/pig-0.18.0/pig-0.18.0.tar.gz")
                .containsEntry("FLOCI_SERVICES_EMR_PIG_SHA256", "6845adb936a3c3bcc71451765953cae4103e410ba2f6c5a47cc9becade0a434a")
                .containsEntry("FLOCI_SERVICES_EMR_TRINO_ENABLED", "false")
                .containsEntry("FLOCI_SERVICES_EMR_TRINO_IMAGE", "trinodb/trino:%s")
                .containsEntry("FLOCI_SERVICES_EMR_TRINO_MEMORY_MB", "2048")
                .containsEntry("FLOCI_SERVICES_EMR_RECONCILE_CONTAINERS_ON_STARTUP", "true");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        EmrConfig.builder()
                .defaultReleaseLabel("emr-7.8.0")
                .clusterStartupDelaySeconds(10)
                .stepDurationSeconds(5)
                .clusterTerminationDelaySeconds(6)
                .runnerMode("docker")
                .dockerNetwork("my-emr-network")
                .imageTemplate("registry.internal/emr-serverless/spark/%s:20250425")
                .hiveImageTemplate("registry.internal/emr-serverless/hive/%s:20250425")
                .yarnNodeMemoryMb(2048)
                .yarnNodeVcores(2)
                .yarnMaxWorkerNodes(1)
                .pigEnabled(true)
                .pigUrls(List.of("https://mirror.internal/pig-0.18.0.tar.gz"))
                .pigSha256("0000000000000000000000000000000000000000000000000000000000000000")
                .trinoEnabled(true)
                .trinoImage("registry.internal/trino:%s")
                .trinoMemoryMb(4096)
                .reconcileContainersOnStartup(false)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_EMR_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_EMR_DEFAULT_RELEASE_LABEL", "emr-7.8.0")
                .containsEntry("FLOCI_SERVICES_EMR_CLUSTER_STARTUP_DELAY_SECONDS", "10")
                .containsEntry("FLOCI_SERVICES_EMR_STEP_DURATION_SECONDS", "5")
                .containsEntry("FLOCI_SERVICES_EMR_CLUSTER_TERMINATION_DELAY_SECONDS", "6")
                .containsEntry("FLOCI_SERVICES_EMR_RUNNER_MODE", "docker")
                .containsEntry("FLOCI_SERVICES_EMR_DOCKER_NETWORK", "my-emr-network")
                .containsEntry("FLOCI_SERVICES_EMR_IMAGE_TEMPLATE", "registry.internal/emr-serverless/spark/%s:20250425")
                .containsEntry("FLOCI_SERVICES_EMR_HIVE_IMAGE_TEMPLATE", "registry.internal/emr-serverless/hive/%s:20250425")
                .containsEntry("FLOCI_SERVICES_EMR_YARN_NODE_MEMORY_MB", "2048")
                .containsEntry("FLOCI_SERVICES_EMR_YARN_NODE_VCORES", "2")
                .containsEntry("FLOCI_SERVICES_EMR_YARN_MAX_WORKER_NODES", "1")
                .containsEntry("FLOCI_SERVICES_EMR_PIG_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_EMR_PIG_URLS", "https://mirror.internal/pig-0.18.0.tar.gz")
                .containsEntry("FLOCI_SERVICES_EMR_PIG_SHA256", "0000000000000000000000000000000000000000000000000000000000000000")
                .containsEntry("FLOCI_SERVICES_EMR_TRINO_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_EMR_TRINO_IMAGE", "registry.internal/trino:%s")
                .containsEntry("FLOCI_SERVICES_EMR_TRINO_MEMORY_MB", "4096")
                .containsEntry("FLOCI_SERVICES_EMR_RECONCILE_CONTAINERS_ON_STARTUP", "false");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        EmrConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_EMR_ENABLED", "false")
                .doesNotContainKey("FLOCI_SERVICES_EMR_DEFAULT_RELEASE_LABEL")
                .doesNotContainKey("FLOCI_SERVICES_EMR_CLUSTER_STARTUP_DELAY_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_EMR_STEP_DURATION_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_EMR_CLUSTER_TERMINATION_DELAY_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_EMR_RUNNER_MODE")
                .doesNotContainKey("FLOCI_SERVICES_EMR_DOCKER_NETWORK")
                .doesNotContainKey("FLOCI_SERVICES_EMR_IMAGE_TEMPLATE")
                .doesNotContainKey("FLOCI_SERVICES_EMR_HIVE_IMAGE_TEMPLATE")
                .doesNotContainKey("FLOCI_SERVICES_EMR_YARN_NODE_MEMORY_MB")
                .doesNotContainKey("FLOCI_SERVICES_EMR_YARN_NODE_VCORES")
                .doesNotContainKey("FLOCI_SERVICES_EMR_YARN_MAX_WORKER_NODES")
                .doesNotContainKey("FLOCI_SERVICES_EMR_PIG_ENABLED")
                .doesNotContainKey("FLOCI_SERVICES_EMR_PIG_URLS")
                .doesNotContainKey("FLOCI_SERVICES_EMR_PIG_SHA256")
                .doesNotContainKey("FLOCI_SERVICES_EMR_TRINO_ENABLED")
                .doesNotContainKey("FLOCI_SERVICES_EMR_TRINO_IMAGE")
                .doesNotContainKey("FLOCI_SERVICES_EMR_TRINO_MEMORY_MB")
                .doesNotContainKey("FLOCI_SERVICES_EMR_RECONCILE_CONTAINERS_ON_STARTUP");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        EmrConfig config = EmrConfig.builder()
                .enabled(false)
                .defaultReleaseLabel("emr-6.0.0")
                .clusterStartupDelaySeconds(5)
                .stepDurationSeconds(5)
                .clusterTerminationDelaySeconds(6)
                .runnerMode("docker")
                .dockerNetwork("my-emr-network")
                .imageTemplate("registry.internal/emr-serverless/spark/%s:20250425")
                .hiveImageTemplate("registry.internal/emr-serverless/hive/%s:20250425")
                .yarnNodeMemoryMb(2048)
                .yarnNodeVcores(2)
                .yarnMaxWorkerNodes(1)
                .pigEnabled(true)
                .pigUrls(List.of("https://mirror.internal/pig-0.18.0.tar.gz"))
                .pigSha256("0000000000000000000000000000000000000000000000000000000000000000")
                .trinoEnabled(true)
                .trinoImage("registry.internal/trino:%s")
                .trinoMemoryMb(4096)
                .reconcileContainersOnStartup(false)
                .build();
        EmrConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.getDefaultReleaseLabel()).isEqualTo("emr-6.0.0");
        assertThat(copy.getClusterStartupDelaySeconds()).isEqualTo(5);
        assertThat(copy.getStepDurationSeconds()).isEqualTo(5);
        assertThat(copy.getClusterTerminationDelaySeconds()).isEqualTo(6);
        assertThat(copy.getRunnerMode()).isEqualTo("docker");
        assertThat(copy.getDockerNetwork()).contains("my-emr-network");
        assertThat(copy.getImageTemplate()).contains("registry.internal/emr-serverless/spark/%s:20250425");
        assertThat(copy.getHiveImageTemplate()).contains("registry.internal/emr-serverless/hive/%s:20250425");
        assertThat(copy.getYarnNodeMemoryMb()).isEqualTo(2048);
        assertThat(copy.getYarnNodeVcores()).isEqualTo(2);
        assertThat(copy.getYarnMaxWorkerNodes()).isEqualTo(1);
        assertThat(copy.isPigEnabled()).isTrue();
        assertThat(copy.getPigUrls()).isEqualTo(List.of("https://mirror.internal/pig-0.18.0.tar.gz"));
        assertThat(copy.getPigSha256()).isEqualTo("0000000000000000000000000000000000000000000000000000000000000000");
        assertThat(copy.isTrinoEnabled()).isTrue();
        assertThat(copy.getTrinoImage()).isEqualTo("registry.internal/trino:%s");
        assertThat(copy.getTrinoMemoryMb()).isEqualTo(4096);
        assertThat(copy.isReconcileContainersOnStartup()).isFalse();
    }

    @Test
    void shouldRequireDockerSocketOnlyInDockerRunnerMode() {
        assertThat(EmrConfig.builder().build().requiresDockerSocket()).isFalse();
        assertThat(EmrConfig.builder().runnerMode("immediate").build().requiresDockerSocket()).isFalse();
        assertThat(EmrConfig.builder().runnerMode("docker").build().requiresDockerSocket()).isTrue();
        assertThat(EmrConfig.builder().runnerMode("DOCKER").build().requiresDockerSocket()).isTrue();
        assertThat(EmrConfig.builder().runnerMode("docker").enabled(false).build().requiresDockerSocket()).isFalse();
    }

}
