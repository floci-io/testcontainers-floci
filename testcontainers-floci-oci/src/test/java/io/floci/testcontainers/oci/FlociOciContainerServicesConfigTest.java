package io.floci.testcontainers.oci;

import io.floci.testcontainers.oci.config.AuthConfig;
import org.junit.jupiter.api.Test;

import java.util.List;

import java.util.function.Consumer;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies that every configuration exposed by {@link FlociOciContainer} is actually picked up by the
 * container: the changed value survives the {@code with*Config(...)} round-trip, the matching
 * {@code FLOCI_OCI_*} environment variable is applied, and the container's port mappings are wired.
 *
 * <p>There is exactly one test method per service config class in {@code config/services/} plus one
 * per cross-cutting config class in {@code config/}.
 */
class FlociOciContainerServicesConfigTest {

    /**
     * Applies {@code configurer} to a fresh {@link FlociOciContainer}, then asserts that:
     * <ol>
     *   <li>the changed property is readable again via {@code get*Config()}
     *       ({@code actualValue} equals {@code expectedValue}),</li>
     *   <li>the container has the environment variable {@code envKey=envValue}, and</li>
     *   <li>the container exposes the main Floci OCI port.</li>
     * </ol>
     */
    private static void assertConfigWired(
            Consumer<FlociOciContainer> configurer,
            Function<FlociOciContainer, Object> actualValue,
            Object expectedValue,
            String envKey,
            String envValue) {
        try (FlociOciContainer container = new FlociOciContainer()) {
            configurer.accept(container);

            assertThat(actualValue.apply(container))
                    .as("value retrieved via get*Config()")
                    .isEqualTo(expectedValue);
            assertThat(container.getEnvMap())
                    .as("environment variable applied to the Floci OCI container")
                    .containsEntry(envKey, envValue);
            assertThat(container.getExposedPorts())
                    .as("port mapping configured on the Floci OCI container")
                    .contains(FlociOciContainer.PORT);
        }
    }

    // --- Service configs (config/services/) -------------------------------------------------------

    @Test
    void shouldWireIdentityConfigIntoContainer() {
        assertConfigWired(
                c -> c.withIdentityConfig(cfg -> cfg.enabled(false)),
                c -> c.getIdentityConfig().isEnabled(), false,
                "FLOCI_OCI_SERVICES_IDENTITY_ENABLED", "false");
    }

    @Test
    void shouldWireObjectStorageConfigIntoContainer() {
        assertConfigWired(
                c -> c.withObjectStorageConfig(cfg -> cfg.lifecycleSweepIntervalSeconds(5)),
                c -> c.getObjectStorageConfig().getLifecycleSweepIntervalSeconds(), 5L,
                "FLOCI_OCI_SERVICES_OBJECTSTORAGE_LIFECYCLE_SWEEP_INTERVAL_SECONDS", "5");
    }

    @Test
    void shouldWireQueueConfigIntoContainer() {
        assertConfigWired(
                c -> c.withQueueConfig(cfg -> cfg.enabled(false)),
                c -> c.getQueueConfig().isEnabled(), false,
                "FLOCI_OCI_SERVICES_QUEUE_ENABLED", "false");
    }

    @Test
    void shouldWireKmsConfigIntoContainer() {
        assertConfigWired(
                c -> c.withKmsConfig(cfg -> cfg.enabled(false)),
                c -> c.getKmsConfig().isEnabled(), false,
                "FLOCI_OCI_SERVICES_KMS_ENABLED", "false");
    }

    @Test
    void shouldWireVaultConfigIntoContainer() {
        assertConfigWired(
                c -> c.withVaultConfig(cfg -> cfg.enabled(false)),
                c -> c.getVaultConfig().isEnabled(), false,
                "FLOCI_OCI_SERVICES_VAULT_ENABLED", "false");
    }

    @Test
    void shouldWireStreamingConfigIntoContainer() {
        assertConfigWired(
                c -> c.withStreamingConfig(cfg -> cfg.mock(true)),
                c -> c.getStreamingConfig().isMock(), true,
                "FLOCI_OCI_SERVICES_STREAMING_MOCK", "true");
    }

    @Test
    void shouldWireFunctionsConfigIntoContainer() {
        assertConfigWired(
                c -> c.withFunctionsConfig(cfg -> cfg.mock(true)),
                c -> c.getFunctionsConfig().isMock(), true,
                "FLOCI_OCI_SERVICES_FUNCTIONS_MOCK", "true");
    }

    @Test
    void shouldWireOkeConfigIntoContainer() {
        assertConfigWired(
                c -> c.withOkeConfig(cfg -> cfg.mock(true)),
                c -> c.getOkeConfig().isMock(), true,
                "FLOCI_OCI_SERVICES_OKE_MOCK", "true");
    }

    @Test
    void shouldWireOrganizationsConfigIntoContainer() {
        assertConfigWired(
                c -> c.withOrganizationsConfig(cfg -> cfg.enabled(false)),
                c -> c.getOrganizationsConfig().isEnabled(), false,
                "FLOCI_OCI_SERVICES_ORGANIZATIONS_ENABLED", "false");
    }

    @Test
    void shouldWireGovernanceRulesConfigIntoContainer() {
        assertConfigWired(
                c -> c.withGovernanceRulesConfig(cfg -> cfg.enabled(false)),
                c -> c.getGovernanceRulesConfig().isEnabled(), false,
                "FLOCI_OCI_SERVICES_GOVERNANCERULES_ENABLED", "false");
    }

    @Test
    void shouldWirePsqlConfigIntoContainer() {
        assertConfigWired(
                c -> c.withPsqlConfig(cfg -> cfg.mock(true)),
                c -> c.getPsqlConfig().isMock(), true,
                "FLOCI_OCI_SERVICES_PSQL_MOCK", "true");
    }

    @Test
    void shouldWireMysqlConfigIntoContainer() {
        assertConfigWired(
                c -> c.withMysqlConfig(cfg -> cfg.mock(true)),
                c -> c.getMysqlConfig().isMock(), true,
                "FLOCI_OCI_SERVICES_MYSQL_MOCK", "true");
    }

    @Test
    void shouldWireDatabaseConfigIntoContainer() {
        assertConfigWired(
                c -> c.withDatabaseConfig(cfg -> cfg.mock(true)),
                c -> c.getDatabaseConfig().isMock(), true,
                "FLOCI_OCI_SERVICES_DATABASE_MOCK", "true");
    }

    @Test
    void shouldWireRedisConfigIntoContainer() {
        assertConfigWired(
                c -> c.withRedisConfig(cfg -> cfg.mock(true)),
                c -> c.getRedisConfig().isMock(), true,
                "FLOCI_OCI_SERVICES_REDIS_MOCK", "true");
    }

    @Test
    void shouldWireEventsConfigIntoContainer() {
        assertConfigWired(
                c -> c.withEventsConfig(cfg -> cfg.enabled(false)),
                c -> c.getEventsConfig().isEnabled(), false,
                "FLOCI_OCI_SERVICES_EVENTS_ENABLED", "false");
    }

    @Test
    void shouldWireNotificationsConfigIntoContainer() {
        assertConfigWired(
                c -> c.withNotificationsConfig(cfg -> cfg.enabled(false)),
                c -> c.getNotificationsConfig().isEnabled(), false,
                "FLOCI_OCI_SERVICES_NOTIFICATIONS_ENABLED", "false");
    }

    @Test
    void shouldWireMonitoringConfigIntoContainer() {
        assertConfigWired(
                c -> c.withMonitoringConfig(cfg -> cfg.alarmEvaluationIntervalSeconds(5)),
                c -> c.getMonitoringConfig().getAlarmEvaluationIntervalSeconds(), 5,
                "FLOCI_OCI_SERVICES_MONITORING_ALARM_EVALUATION_INTERVAL_SECONDS", "5");
    }

    @Test
    void shouldWireLoggingConfigIntoContainer() {
        assertConfigWired(
                c -> c.withLoggingConfig(cfg -> cfg.enabled(false)),
                c -> c.getLoggingConfig().isEnabled(), false,
                "FLOCI_OCI_SERVICES_LOGGING_ENABLED", "false");
    }

    @Test
    void shouldWireNosqlConfigIntoContainer() {
        assertConfigWired(
                c -> c.withNosqlConfig(cfg -> cfg.ttlSweepIntervalSeconds(5)),
                c -> c.getNosqlConfig().getTtlSweepIntervalSeconds(), 5,
                "FLOCI_OCI_SERVICES_NOSQL_TTL_SWEEP_INTERVAL_SECONDS", "5");
    }

    @Test
    void shouldWireDnsConfigIntoContainer() {
        assertConfigWired(
                c -> c.withDnsConfig(cfg -> cfg.enabled(false)),
                c -> c.getDnsConfig().isEnabled(), false,
                "FLOCI_OCI_SERVICES_DNS_ENABLED", "false");
    }

    @Test
    void shouldWireNetworkingConfigIntoContainer() {
        assertConfigWired(
                c -> c.withNetworkingConfig(cfg -> cfg.enabled(false)),
                c -> c.getNetworkingConfig().isEnabled(), false,
                "FLOCI_OCI_SERVICES_NETWORKING_ENABLED", "false");
    }

    @Test
    void shouldWireArtifactsConfigIntoContainer() {
        assertConfigWired(
                c -> c.withArtifactsConfig(cfg -> cfg.mock(true)),
                c -> c.getArtifactsConfig().isMock(), true,
                "FLOCI_OCI_SERVICES_ARTIFACTS_MOCK", "true");
    }

    @Test
    void shouldWireContainerInstancesConfigIntoContainer() {
        assertConfigWired(
                c -> c.withContainerInstancesConfig(cfg -> cfg.mock(true)),
                c -> c.getContainerInstancesConfig().isMock(), true,
                "FLOCI_OCI_SERVICES_CONTAINERINSTANCES_MOCK", "true");
    }

    @Test
    void shouldWireApiGatewayConfigIntoContainer() {
        assertConfigWired(
                c -> c.withApiGatewayConfig(cfg -> cfg.enabled(false)),
                c -> c.getApiGatewayConfig().isEnabled(), false,
                "FLOCI_OCI_SERVICES_APIGATEWAY_ENABLED", "false");
    }

    @Test
    void shouldWireLoadBalancerConfigIntoContainer() {
        assertConfigWired(
                c -> c.withLoadBalancerConfig(cfg -> cfg.enabled(false)),
                c -> c.getLoadBalancerConfig().isEnabled(), false,
                "FLOCI_OCI_SERVICES_LOADBALANCER_ENABLED", "false");
    }

    // --- Cross-cutting configs (config/) ----------------------------------------------------------

    @Test
    void shouldWireAuthConfigIntoContainer() {
        assertConfigWired(
                c -> c.withAuthConfig(cfg -> cfg.requireSignature(true)),
                c -> c.getAuthConfig().isRequireSignature(), true,
                "FLOCI_OCI_AUTH_REQUIRE_SIGNATURE", "true");
    }

    @Test
    void shouldWireTlsConfigIntoContainer() {
        assertConfigWired(
                c -> c.withTlsConfig(cfg -> cfg.enabled(true)),
                c -> c.getTlsConfig().isEnabled(), true,
                "FLOCI_OCI_TLS_ENABLED", "true");
    }
    @Test
    void shouldRemoveGeneratedTrustedKeysWhenCleared() {
        try (FlociOciContainer container = new FlociOciContainer()) {
            container.withAuthConfig(c -> c.trustedPublicKeys(List.of("/keys/old.pem")));
            container.withAuthConfig(c -> c.trustedPublicKeys(null));
            assertThat(container.getAuthConfig().getTrustedPublicKeys()).isEmpty();
            assertThat(container.getEnvMap()).doesNotContainKey("FLOCI_OCI_AUTH_TRUSTED_PUBLIC_KEYS");
        }
    }

    @Test
    void shouldKeepEqualExplicitTrustedKeysWhenTypedListIsCleared() {
        try (FlociOciContainer container = new FlociOciContainer()) {
            container.withAuthConfig(c -> c.trustedPublicKeys(List.of("/keys/caller.pem")));
            container.withEnv("FLOCI_OCI_AUTH_TRUSTED_PUBLIC_KEYS", "/keys/caller.pem");
            container.withAuthConfig(c -> c.trustedPublicKeys(null));
            assertThat(container.getEnvMap())
                    .containsEntry("FLOCI_OCI_AUTH_TRUSTED_PUBLIC_KEYS", "/keys/caller.pem");
        }
    }

    @Test
    void shouldKeepExplicitAuthSettingsWhenDisablingServices() {
        try (FlociOciContainer container = new FlociOciContainer()) {
            container.withEnv("FLOCI_OCI_AUTH_SIGNATURE_VERIFICATION", "strict");
            container.withEnv("FLOCI_OCI_AUTH_REQUIRE_SIGNATURE", "true");
            container.disableAllServices();
            assertThat(container.getEnvMap())
                    .containsEntry("FLOCI_OCI_AUTH_SIGNATURE_VERIFICATION", "strict")
                    .containsEntry("FLOCI_OCI_AUTH_REQUIRE_SIGNATURE", "true");
        }
    }

    @Test
    void shouldReapplyTypedAuthSettingsWithoutExplicitOverrides() {
        try (FlociOciContainer container = new FlociOciContainer()) {
            container.withAuthConfig(c -> c.requireSignature(true)
                    .signatureVerification(AuthConfig.SignatureVerification.STRICT));
            container.disableAllServices();
            assertThat(container.getEnvMap())
                    .containsEntry("FLOCI_OCI_AUTH_SIGNATURE_VERIFICATION", "strict")
                    .containsEntry("FLOCI_OCI_AUTH_REQUIRE_SIGNATURE", "true");
        }
    }

    @Test
    void shouldKeepEqualTrustedKeysWrittenThroughTheEnvironmentMap() {
        try (FlociOciContainer container = new FlociOciContainer()) {
            container.withAuthConfig(c -> c.trustedPublicKeys(List.of("/keys/caller.pem")));
            container.getEnvMap().put("FLOCI_OCI_AUTH_TRUSTED_PUBLIC_KEYS", "/keys/caller.pem");
            container.withAuthConfig(c -> c.trustedPublicKeys(null));
            assertThat(container.getEnvMap())
                    .containsEntry("FLOCI_OCI_AUTH_TRUSTED_PUBLIC_KEYS", "/keys/caller.pem");
        }
    }

    @Test
    void shouldPreserveAuthEnvironmentEntryEditsAndRemovals() {
        try (FlociOciContainer container = new FlociOciContainer()) {
            container.getEnvMap().entrySet().stream()
                    .filter(entry -> entry.getKey().equals("FLOCI_OCI_AUTH_SIGNATURE_VERIFICATION"))
                    .findFirst().orElseThrow().setValue("strict");
            container.getEnvMap().keySet().remove("FLOCI_OCI_AUTH_REQUIRE_SIGNATURE");
            container.disableAllServices();
            assertThat(container.getEnvMap())
                    .containsEntry("FLOCI_OCI_AUTH_SIGNATURE_VERIFICATION", "strict")
                    .doesNotContainKey("FLOCI_OCI_AUTH_REQUIRE_SIGNATURE");
        }
    }

}
