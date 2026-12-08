package io.floci.testcontainers.az;

import io.floci.testcontainers.core.ControlPlanePaths;
import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks the {@link FlociAzContainer#DESCRIPTOR} and the Docker socket services against the reference of the
 * specification, which the other language ports check their tables against.
 */
class FlociAzContainerDescriptorTest {

    @Test
    void shouldDescribeFlociAzure() {
        assertThat(FlociAzContainer.DESCRIPTOR.getName()).isEqualTo("az");
        assertThat(FlociAzContainer.DESCRIPTOR.getImage()).isEqualTo("floci/floci-az");
        assertThat(FlociAzContainer.DESCRIPTOR.getPort()).isEqualTo(4577);
        assertThat(FlociAzContainer.DESCRIPTOR.getEnvPrefix()).isEqualTo("FLOCI_AZ_");
        assertThat(FlociAzContainer.DESCRIPTOR.getControlPlanePaths()).isEqualTo(ControlPlanePaths.CONTRACT);
        assertThat(FlociAzContainer.DESCRIPTOR.getLegacyControlPlanePaths().getHealthPath()).isEqualTo("/_floci/health");
        assertThat(FlociAzContainer.DESCRIPTOR.getLegacyControlPlanePaths().getInitPath()).isEmpty();
        assertThat(FlociAzContainer.DESCRIPTOR.getLegacyControlPlanePaths().getResetPath()).contains("/_admin/reset");
        assertThat(FlociAzContainer.DESCRIPTOR.getLegacyControlPlanePaths().getTlsCertPath()).contains("/_floci/tls-cert");
        assertThat(FlociAzContainer.DESCRIPTOR.getLogLevelEnvVar()).isEqualTo("QUARKUS_LOG_CATEGORY__IO_FLOCI_AZ__LEVEL");
        assertThat(FlociAzContainer.DESCRIPTOR.getNetworkEnvVar()).isEqualTo("FLOCI_AZ_SERVICES_DOCKER_NETWORK");
        assertThat(FlociAzContainer.DESCRIPTOR.getResourceNamespaceEnvVar()).isEqualTo("FLOCI_AZ_DOCKER_RESOURCE_NAMESPACE");
        assertThat(FlociAzContainer.DESCRIPTOR.getTlsHttpsPortEnvVar()).isEqualTo("FLOCI_AZ_TLS_HTTPS_PORT");
    }

    @Test
    void shouldApplyDefaultEnv() {
        try (FlociAzContainer container = new FlociAzContainer()) {
            assertThat(container.getEnvMap())
                    .containsEntry("FLOCI_AZ_DOCKER_ENDPOINT_MODE", "published")
                    .containsEntry("FLOCI_AZ_TLS_HTTPS_PORT", "0");
        }
    }

    @Test
    void shouldRequireDockerSocketForReferenceServicesByDefault() {
        // Service Bus, ACI, VM and Container Apps are mocked by default; Cosmos DB runs no engine sidecar and
        // Azure SQL has no data plane until the SQL Server EULA is accepted
        try (FlociAzContainer container = new FlociAzContainer()) {
            assertThat(container.getServiceConfigs())
                    .filteredOn(AbstractServiceConfig::requiresDockerSocket)
                    .map(config -> config.getClass().getSimpleName())
                    .containsExactlyInAnyOrder(
                            "AcrConfig", "AksConfig", "EventHubConfig", "FunctionsConfig", "MariaDbConfig",
                            "MySqlConfig", "PostgresConfig", "RedisConfig", "SearchConfig");
        }
    }

    @Test
    void shouldRequireDockerSocketForAllReferenceServicesWhenTheySpawnContainers() {
        try (FlociAzContainer container = new FlociAzContainer()
                .withServiceBusConfig(c -> c.mocked(false))
                .withAciConfig(c -> c.mocked(false))
                .withVmConfig(c -> c.mocked(false))
                .withContainerAppsConfig(c -> c.mocked(false))
                .withCosmosConfig(c -> c.mongodb(m -> m.enabled(true)))
                .withSqlConfig(c -> c.acceptEula("Y"))) {
            assertThat(container.getServiceConfigs())
                    .filteredOn(AbstractServiceConfig::requiresDockerSocket)
                    .map(config -> config.getClass().getSimpleName())
                    .containsExactlyInAnyOrder(
                            "AciConfig", "AcrConfig", "AksConfig", "ContainerAppsConfig", "CosmosConfig", "EventHubConfig",
                            "FunctionsConfig", "MariaDbConfig", "MySqlConfig", "PostgresConfig", "RedisConfig",
                            "SearchConfig", "ServiceBusConfig", "SqlConfig", "VmConfig");
        }
    }

    @Test
    void shouldNotRequireDockerSocketWhenAllServicesAreDisabled() {
        try (FlociAzContainer container = new FlociAzContainer().disableAllServices()) {
            assertThat(container.getServiceConfigs()).isNotEmpty();
            assertThat(container.getServiceConfigs())
                    .filteredOn(AbstractServiceConfig::requiresDockerSocket)
                    .map(config -> config.getClass().getSimpleName())
                    .isEmpty();
        }
    }
}
