package io.floci.testcontainers.gcp;

import io.floci.testcontainers.gcp.config.services.IamConfig;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies that every configuration exposed by {@link FlociGcpContainer} is actually picked up by the
 * container: the changed value survives the {@code with*Config(...)} round-trip, the matching
 * {@code FLOCI_GCP_*} environment variable is applied, and the container's port mappings are wired.
 *
 * <p>There is exactly one test method per service config class in {@code config/services/} plus one
 * per cross-cutting config class in {@code config/}.
 */
class FlociGcpContainerServicesConfigTest {

    /**
     * Applies {@code configurer} to a fresh {@link FlociGcpContainer}, then asserts that:
     * <ol>
     *   <li>the changed property is readable again via {@code get*Config()}
     *       ({@code actualValue} equals {@code expectedValue}),</li>
     *   <li>the container has the environment variable {@code envKey=envValue}, and</li>
     *   <li>the container exposes the main Floci GCP port.</li>
     * </ol>
     */
    private static void assertConfigWired(
            Consumer<FlociGcpContainer> configurer,
            Function<FlociGcpContainer, Object> actualValue,
            Object expectedValue,
            String envKey,
            String envValue) {
        try (FlociGcpContainer container = new FlociGcpContainer()) {
            configurer.accept(container);

            assertThat(actualValue.apply(container))
                    .as("value retrieved via get*Config()")
                    .isEqualTo(expectedValue);
            assertThat(container.getEnvMap())
                    .as("environment variable applied to the Floci GCP container")
                    .containsEntry(envKey, envValue);
            assertThat(container.getExposedPorts())
                    .as("port mapping configured on the Floci GCP container")
                    .contains(FlociGcpContainer.PORT);
        }
    }

    // --- Service configs (config/services/) -------------------------------------------------------

    @Test
    void shouldWireComputeConfigIntoContainer() {
        assertConfigWired(
                c -> c.withComputeConfig(cfg -> cfg.operationDelayMs(0)),
                c -> c.getComputeConfig().getOperationDelayMs(), 0L,
                "FLOCI_GCP_SERVICES_COMPUTE_OPERATION_DELAY_MS", "0");
    }

    @Test
    void shouldWireGcsConfigIntoContainer() {
        assertConfigWired(
                c -> c.withGcsConfig(cfg -> cfg.uploadSessionIdleTimeoutSeconds(3600)),
                c -> c.getGcsConfig().getUploadSessionIdleTimeoutSeconds(), 3600L,
                "FLOCI_GCP_SERVICES_GCS_UPLOAD_SESSION_IDLE_TIMEOUT_SECONDS", "3600");
    }

    @Test
    void shouldWirePubSubConfigIntoContainer() {
        assertConfigWired(
                c -> c.withPubSubConfig(cfg -> cfg.enabled(false)),
                c -> c.getPubSubConfig().isEnabled(), false,
                "FLOCI_GCP_SERVICES_PUBSUB_ENABLED", "false");
    }

    @Test
    void shouldWireFirestoreConfigIntoContainer() {
        assertConfigWired(
                c -> c.withFirestoreConfig(cfg -> cfg.enabled(false)),
                c -> c.getFirestoreConfig().isEnabled(), false,
                "FLOCI_GCP_SERVICES_FIRESTORE_ENABLED", "false");
    }

    @Test
    void shouldWireDatastoreConfigIntoContainer() {
        assertConfigWired(
                c -> c.withDatastoreConfig(cfg -> cfg.enabled(false)),
                c -> c.getDatastoreConfig().isEnabled(), false,
                "FLOCI_GCP_SERVICES_DATASTORE_ENABLED", "false");
    }

    @Test
    void shouldWireIamConfigIntoContainer() {
        assertConfigWired(
                c -> c.withIamConfig(cfg -> cfg.authorizationMode(IamConfig.AuthorizationMode.ENFORCE)),
                c -> c.getIamConfig().getAuthorizationMode(), IamConfig.AuthorizationMode.ENFORCE,
                "FLOCI_GCP_SERVICES_IAM_AUTHORIZATION_MODE", "enforce");
    }

    @Test
    void shouldWireIamCredentialsConfigIntoContainer() {
        assertConfigWired(
                c -> c.withIamCredentialsConfig(cfg -> cfg.enabled(false)),
                c -> c.getIamCredentialsConfig().isEnabled(), false,
                "FLOCI_GCP_SERVICES_IAMCREDENTIALS_ENABLED", "false");
    }

    @Test
    void shouldWireStsConfigIntoContainer() {
        assertConfigWired(
                c -> c.withStsConfig(cfg -> cfg.allowPrivateOidcDiscovery(true)),
                c -> c.getStsConfig().isAllowPrivateOidcDiscovery(), true,
                "FLOCI_GCP_SERVICES_STS_ALLOW_PRIVATE_OIDC_DISCOVERY", "true");
    }

    @Test
    void shouldWireSecretManagerConfigIntoContainer() {
        assertConfigWired(
                c -> c.withSecretManagerConfig(cfg -> cfg.enabled(false)),
                c -> c.getSecretManagerConfig().isEnabled(), false,
                "FLOCI_GCP_SERVICES_SECRETMANAGER_ENABLED", "false");
    }

    @Test
    void shouldWireLoggingConfigIntoContainer() {
        assertConfigWired(
                c -> c.withLoggingConfig(cfg -> cfg.enabled(false)),
                c -> c.getLoggingConfig().isEnabled(), false,
                "FLOCI_GCP_SERVICES_LOGGING_ENABLED", "false");
    }

    @Test
    void shouldWireKmsConfigIntoContainer() {
        assertConfigWired(
                c -> c.withKmsConfig(cfg -> cfg.enabled(false)),
                c -> c.getKmsConfig().isEnabled(), false,
                "FLOCI_GCP_SERVICES_KMS_ENABLED", "false");
    }

    @Test
    void shouldWireKafkaConfigIntoContainer() {
        assertConfigWired(
                c -> c.withKafkaConfig(cfg -> cfg.mock(true)),
                c -> c.getKafkaConfig().isMock(), true,
                "FLOCI_GCP_SERVICES_KAFKA_MOCK", "true");
    }

    @Test
    void shouldWireCloudSqlConfigIntoContainer() {
        assertConfigWired(
                c -> c.withCloudSqlConfig(cfg -> cfg.mock(true)),
                c -> c.getCloudSqlConfig().isMock(), true,
                "FLOCI_GCP_SERVICES_CLOUDSQL_MOCK", "true");
    }

    @Test
    void shouldWireCloudTasksConfigIntoContainer() {
        assertConfigWired(
                c -> c.withCloudTasksConfig(cfg -> cfg.enabled(false)),
                c -> c.getCloudTasksConfig().isEnabled(), false,
                "FLOCI_GCP_SERVICES_CLOUDTASKS_ENABLED", "false");
    }

    @Test
    void shouldWireCloudRunConfigIntoContainer() {
        assertConfigWired(
                c -> c.withCloudRunConfig(cfg -> cfg.mock(true)),
                c -> c.getCloudRunConfig().isMock(), true,
                "FLOCI_GCP_SERVICES_CLOUDRUN_MOCK", "true");
    }

    @Test
    void shouldWireCloudFunctionsConfigIntoContainer() {
        assertConfigWired(
                c -> c.withCloudFunctionsConfig(cfg -> cfg.enabled(false)),
                c -> c.getCloudFunctionsConfig().isEnabled(), false,
                "FLOCI_GCP_SERVICES_CLOUDFUNCTIONS_ENABLED", "false");
    }

    @Test
    void shouldWireMonitoringConfigIntoContainer() {
        assertConfigWired(
                c -> c.withMonitoringConfig(cfg -> cfg.evaluationIntervalSeconds(5)),
                c -> c.getMonitoringConfig().getEvaluationIntervalSeconds(), 5L,
                "FLOCI_GCP_SERVICES_MONITORING_EVALUATION_INTERVAL_SECONDS", "5");
    }

    @Test
    void shouldWireSchedulerConfigIntoContainer() {
        assertConfigWired(
                c -> c.withSchedulerConfig(cfg -> cfg.invocationEnabled(false)),
                c -> c.getSchedulerConfig().isInvocationEnabled(), false,
                "FLOCI_GCP_SERVICES_SCHEDULER_INVOCATION_ENABLED", "false");
    }

    @Test
    void shouldWireEventarcConfigIntoContainer() {
        assertConfigWired(
                c -> c.withEventarcConfig(cfg -> cfg.enabled(false)),
                c -> c.getEventarcConfig().isEnabled(), false,
                "FLOCI_GCP_SERVICES_EVENTARC_ENABLED", "false");
    }

    @Test
    void shouldWireGkeConfigIntoContainer() {
        assertConfigWired(
                c -> c.withGkeConfig(cfg -> cfg.mock(true)),
                c -> c.getGkeConfig().isMock(), true,
                "FLOCI_GCP_SERVICES_GKE_MOCK", "true");
    }

    @Test
    void shouldWireServiceUsageConfigIntoContainer() {
        assertConfigWired(
                c -> c.withServiceUsageConfig(cfg -> cfg.enforcementEnabled(true)),
                c -> c.getServiceUsageConfig().isEnforcementEnabled(), true,
                "FLOCI_GCP_SERVICES_SERVICEUSAGE_ENFORCEMENT_ENABLED", "true");
    }

    @Test
    void shouldWireResourceManagerConfigIntoContainer() {
        assertConfigWired(
                c -> c.withResourceManagerConfig(cfg -> cfg.enabled(false)),
                c -> c.getResourceManagerConfig().isEnabled(), false,
                "FLOCI_GCP_SERVICES_RESOURCEMANAGER_ENABLED", "false");
    }

    @Test
    void shouldWireCloudBillingConfigIntoContainer() {
        assertConfigWired(
                c -> c.withCloudBillingConfig(cfg -> cfg.enabled(false)),
                c -> c.getCloudBillingConfig().isEnabled(), false,
                "FLOCI_GCP_SERVICES_CLOUDBILLING_ENABLED", "false");
    }

    @Test
    void shouldWireBillingBudgetsConfigIntoContainer() {
        assertConfigWired(
                c -> c.withBillingBudgetsConfig(cfg -> cfg.enabled(false)),
                c -> c.getBillingBudgetsConfig().isEnabled(), false,
                "FLOCI_GCP_SERVICES_BILLINGBUDGETS_ENABLED", "false");
    }

    @Test
    void shouldWireFirebaseAuthConfigIntoContainer() {
        assertConfigWired(
                c -> c.withFirebaseAuthConfig(cfg -> cfg.enabled(false)),
                c -> c.getFirebaseAuthConfig().isEnabled(), false,
                "FLOCI_GCP_SERVICES_FIREBASEAUTH_ENABLED", "false");
    }

    @Test
    void shouldWireBigQueryConfigIntoContainer() {
        assertConfigWired(
                c -> c.withBigQueryConfig(cfg -> cfg.mock(true)),
                c -> c.getBigQueryConfig().isMock(), true,
                "FLOCI_GCP_SERVICES_BIGQUERY_MOCK", "true");
    }

    // --- Cross-cutting configs (config/) -----------------------------------------------------------

    @Test
    void shouldWireLocationsConfigIntoContainer() {
        assertConfigWired(
                c -> c.withLocationsConfig(cfg -> cfg.strict(true)),
                c -> c.getLocationsConfig().isStrict(), true,
                "FLOCI_GCP_LOCATIONS_STRICT", "true");
    }

    @Test
    void shouldWireProjectsConfigIntoContainer() {
        assertConfigWired(
                c -> c.withProjectsConfig(cfg -> cfg.strict(true)),
                c -> c.getProjectsConfig().isStrict(), true,
                "FLOCI_GCP_PROJECTS_STRICT", "true");
    }

    @Test
    void shouldWireTlsConfigIntoContainer() {
        assertConfigWired(
                c -> c.withTlsConfig(cfg -> cfg.enabled(true)),
                c -> c.getTlsConfig().isEnabled(), true,
                "FLOCI_GCP_TLS_ENABLED", "true");
    }
}
