package io.floci.testcontainers.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class GlueConfigTest {

    @Test
    void shouldApplyDefaultGlueConfig() {
        GlueConfig config = GlueConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.getJobRunDurationSeconds()).isEqualTo(0);
        assertThat(config.getCrawlerRunDurationSeconds()).isEqualTo(0);
        assertThat(config.getRunnerMode()).isEqualTo("immediate");
        assertThat(config.getImage()).isEqualTo("public.ecr.aws/glue/aws-glue-libs:5");
        assertThat(config.getDockerNetwork()).isEmpty();
    }

    @Test
    void shouldApplyCustomGlueConfig() {
        GlueConfig config = GlueConfig.builder()
                .enabled(false)
                .jobRunDurationSeconds(5)
                .crawlerRunDurationSeconds(5)
                .runnerMode("docker")
                .image("registry.internal/glue/aws-glue-libs:5")
                .dockerNetwork("my-network")
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.getJobRunDurationSeconds()).isEqualTo(5);
        assertThat(config.getCrawlerRunDurationSeconds()).isEqualTo(5);
        assertThat(config.getRunnerMode()).isEqualTo("docker");
        assertThat(config.getImage()).isEqualTo("registry.internal/glue/aws-glue-libs:5");
        assertThat(config.getDockerNetwork()).contains("my-network");
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        GlueConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_GLUE_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_GLUE_JOB_RUN_DURATION_SECONDS", "0")
                .containsEntry("FLOCI_SERVICES_GLUE_CRAWLER_RUN_DURATION_SECONDS", "0")
                .containsEntry("FLOCI_SERVICES_GLUE_RUNNER_MODE", "immediate")
                .containsEntry("FLOCI_SERVICES_GLUE_IMAGE", "public.ecr.aws/glue/aws-glue-libs:5")
                .doesNotContainKey("FLOCI_SERVICES_GLUE_DOCKER_NETWORK");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        GlueConfig.builder()
                .jobRunDurationSeconds(5)
                .crawlerRunDurationSeconds(5)
                .runnerMode("docker")
                .image("registry.internal/glue/aws-glue-libs:5")
                .dockerNetwork("my-network")
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_GLUE_JOB_RUN_DURATION_SECONDS", "5")
                .containsEntry("FLOCI_SERVICES_GLUE_CRAWLER_RUN_DURATION_SECONDS", "5")
                .containsEntry("FLOCI_SERVICES_GLUE_RUNNER_MODE", "docker")
                .containsEntry("FLOCI_SERVICES_GLUE_IMAGE", "registry.internal/glue/aws-glue-libs:5")
                .containsEntry("FLOCI_SERVICES_GLUE_DOCKER_NETWORK", "my-network");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        GlueConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_GLUE_ENABLED", "false")
                .doesNotContainKey("FLOCI_SERVICES_GLUE_JOB_RUN_DURATION_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_GLUE_CRAWLER_RUN_DURATION_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_GLUE_RUNNER_MODE")
                .doesNotContainKey("FLOCI_SERVICES_GLUE_IMAGE")
                .doesNotContainKey("FLOCI_SERVICES_GLUE_DOCKER_NETWORK");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        GlueConfig config = GlueConfig.builder()
                .enabled(false)
                .jobRunDurationSeconds(5)
                .crawlerRunDurationSeconds(5)
                .runnerMode("docker")
                .image("registry.internal/glue/aws-glue-libs:5")
                .dockerNetwork("my-network")
                .build();
        GlueConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.getJobRunDurationSeconds()).isEqualTo(5);
        assertThat(copy.getCrawlerRunDurationSeconds()).isEqualTo(5);
        assertThat(copy.getRunnerMode()).isEqualTo("docker");
        assertThat(copy.getImage()).isEqualTo("registry.internal/glue/aws-glue-libs:5");
        assertThat(copy.getDockerNetwork()).contains("my-network");
    }

    @Test
    void shouldRequireDockerSocketOnlyInDockerRunnerMode() {
        assertThat(GlueConfig.builder().build().requiresDockerSocket()).isFalse();
        assertThat(GlueConfig.builder().runnerMode("docker").build().requiresDockerSocket()).isTrue();
        assertThat(GlueConfig.builder().runnerMode("docker").enabled(false).build().requiresDockerSocket()).isFalse();
    }

}
