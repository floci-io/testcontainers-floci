package io.floci.testcontainers;

import io.floci.testcontainers.core.ControlPlanePaths;
import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks the {@link FlociContainer#DESCRIPTOR} and the Docker socket services against the reference of the
 * specification, which the other language ports check their tables against.
 */
class FlociContainerDescriptorTest {

    @Test
    void shouldDescribeFloci() {
        assertThat(FlociContainer.DESCRIPTOR.getName()).isEqualTo("aws");
        assertThat(FlociContainer.DESCRIPTOR.getImage()).isEqualTo("floci/floci");
        assertThat(FlociContainer.DESCRIPTOR.getPort()).isEqualTo(4566);
        assertThat(FlociContainer.DESCRIPTOR.getEnvPrefix()).isEqualTo("FLOCI_");
        assertThat(FlociContainer.DESCRIPTOR.getControlPlanePaths()).isEqualTo(ControlPlanePaths.CONTRACT);
        assertThat(FlociContainer.DESCRIPTOR.getLegacyControlPlanePaths().getHealthPath()).isEqualTo("/_floci/health");
        assertThat(FlociContainer.DESCRIPTOR.getLegacyControlPlanePaths().getInitPath()).contains("/_floci/init");
        assertThat(FlociContainer.DESCRIPTOR.getLegacyControlPlanePaths().getResetPath()).contains("/_floci/state/reset");
        assertThat(FlociContainer.DESCRIPTOR.getLegacyControlPlanePaths().getTlsCertPath()).contains("/_floci/ca.pem");
        assertThat(FlociContainer.DESCRIPTOR.getLogLevelEnvVar()).isEqualTo("QUARKUS_LOG_CATEGORY__IO_GITHUB_HECTORVENT__LEVEL");
        assertThat(FlociContainer.DESCRIPTOR.getNetworkEnvVar()).isEqualTo("FLOCI_SERVICES_DOCKER_NETWORK");
        assertThat(FlociContainer.DESCRIPTOR.getResourceNamespaceEnvVar()).isEqualTo("FLOCI_DOCKER_RESOURCE_NAMESPACE");
        assertThat(FlociContainer.DESCRIPTOR.getTlsHttpsPortEnvVar()).isEqualTo("FLOCI_TLS_AWS_HTTPS_PORT");
        assertThat(FlociContainer.DESCRIPTOR.getDefaultEnv()).isEmpty();
    }

    @Test
    void shouldRequireDockerSocketForReferenceServicesByDefault() {
        try (FlociContainer container = new FlociContainer()) {
            assertThat(container.getServiceConfigs())
                    .filteredOn(AbstractServiceConfig::requiresDockerSocket)
                    .map(config -> config.getClass().getSimpleName())
                    .containsExactlyInAnyOrder(
                            "AmazonMqConfig", "AppSyncConfig", "AthenaConfig", "CodeArtifactConfig",
                            "CodeBuildConfig", "DocumentDbConfig", "DsqlConfig", "Ec2Config", "EcrConfig", "EcsConfig", "EksConfig",
                            "ElastiCacheConfig", "KinesisAnalyticsConfig", "LambdaConfig", "MemoryDbConfig", "MskConfig",
                            "MwaaConfig", "NeptuneConfig", "OpenSearchConfig", "PipesConfig", "RdsConfig", "RedshiftConfig",
                            "SageMakerConfig", "TimestreamInfluxDbConfig", "VerifiedPermissionsConfig");
        }
    }

    @Test
    void shouldRequireDockerSocketForBatchOnlyInDockerRunnerMode() {
        try (FlociContainer container = new FlociContainer().withBatchConfig(c -> c.runnerMode("docker"))) {
            assertThat(container.getServiceConfigs())
                    .filteredOn(AbstractServiceConfig::requiresDockerSocket)
                    .map(config -> config.getClass().getSimpleName())
                    .contains("BatchConfig");
        }
    }

    @Test
    void shouldNotRequireDockerSocketWhenAllServicesAreDisabled() {
        try (FlociContainer container = new FlociContainer().disableAllServices()) {
            assertThat(container.getServiceConfigs()).hasSizeGreaterThan(100);
            assertThat(container.getServiceConfigs())
                    .filteredOn(AbstractServiceConfig::requiresDockerSocket)
                    .map(config -> config.getClass().getSimpleName())
                    .isEmpty();
        }
    }
}
