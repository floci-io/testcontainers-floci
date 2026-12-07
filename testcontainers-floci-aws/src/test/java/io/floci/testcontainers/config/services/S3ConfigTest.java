package io.floci.testcontainers.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class S3ConfigTest {

    @Test
    void shouldApplyDefaultS3Config() {
        S3Config config = S3Config.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.getDefaultPresignExpirySeconds()).isEqualTo(3600);
        assertThat(config.isEnforceAuth()).isFalse();
        assertThat(config.isGlobalBucketNamespace()).isFalse();
        assertThat(config.isRegionRedirect()).isTrue();
        assertThat(config.isLifecycleSweepEnabled()).isTrue();
        assertThat(config.getLifecycleSweepIntervalSeconds()).isEqualTo(60);
        assertThat(config.getRestoreCompletionDelaySeconds()).isEqualTo(0L);
    }

    @Test
    void shouldApplyCustomS3Config() {
        S3Config config = S3Config.builder()
                .enabled(false)
                .defaultPresignExpirySeconds(7200)
                .enforceAuth(true)
                .globalBucketNamespace(true)
                .regionRedirect(false)
                .lifecycleSweepEnabled(false)
                .lifecycleSweepIntervalSeconds(300)
                .restoreCompletionDelaySeconds(30L)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.getDefaultPresignExpirySeconds()).isEqualTo(7200);
        assertThat(config.isEnforceAuth()).isTrue();
        assertThat(config.isGlobalBucketNamespace()).isTrue();
        assertThat(config.isRegionRedirect()).isFalse();
        assertThat(config.isLifecycleSweepEnabled()).isFalse();
        assertThat(config.getLifecycleSweepIntervalSeconds()).isEqualTo(300);
        assertThat(config.getRestoreCompletionDelaySeconds()).isEqualTo(30L);
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        S3Config.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_S3_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_S3_DEFAULT_PRESIGN_EXPIRY_SECONDS", "3600")
                .containsEntry("FLOCI_SERVICES_S3_ENFORCE_AUTH", "false")
                .containsEntry("FLOCI_SERVICES_S3_GLOBAL_BUCKET_NAMESPACE", "false")
                .containsEntry("FLOCI_SERVICES_S3_REGION_REDIRECT", "true")
                .containsEntry("FLOCI_SERVICES_S3_LIFECYCLE_SWEEP_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_S3_LIFECYCLE_SWEEP_INTERVAL_SECONDS", "60")
                .containsEntry("FLOCI_SERVICES_S3_RESTORE_COMPLETION_DELAY_SECONDS", "0");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        S3Config.builder()
                .defaultPresignExpirySeconds(7200)
                .enforceAuth(true)
                .globalBucketNamespace(true)
                .regionRedirect(false)
                .lifecycleSweepEnabled(false)
                .lifecycleSweepIntervalSeconds(300)
                .restoreCompletionDelaySeconds(30L)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_S3_DEFAULT_PRESIGN_EXPIRY_SECONDS", "7200")
                .containsEntry("FLOCI_SERVICES_S3_ENFORCE_AUTH", "true")
                .containsEntry("FLOCI_SERVICES_S3_GLOBAL_BUCKET_NAMESPACE", "true")
                .containsEntry("FLOCI_SERVICES_S3_REGION_REDIRECT", "false")
                .containsEntry("FLOCI_SERVICES_S3_LIFECYCLE_SWEEP_ENABLED", "false")
                .containsEntry("FLOCI_SERVICES_S3_LIFECYCLE_SWEEP_INTERVAL_SECONDS", "300")
                .containsEntry("FLOCI_SERVICES_S3_RESTORE_COMPLETION_DELAY_SECONDS", "30");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        S3Config.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_S3_ENABLED", "false")
                .doesNotContainKey("FLOCI_SERVICES_S3_DEFAULT_PRESIGN_EXPIRY_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_S3_ENFORCE_AUTH")
                .doesNotContainKey("FLOCI_SERVICES_S3_GLOBAL_BUCKET_NAMESPACE")
                .doesNotContainKey("FLOCI_SERVICES_S3_REGION_REDIRECT")
                .doesNotContainKey("FLOCI_SERVICES_S3_LIFECYCLE_SWEEP_ENABLED")
                .doesNotContainKey("FLOCI_SERVICES_S3_LIFECYCLE_SWEEP_INTERVAL_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_S3_RESTORE_COMPLETION_DELAY_SECONDS");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        S3Config config = S3Config.builder()
                .enabled(false)
                .defaultPresignExpirySeconds(7200)
                .enforceAuth(true)
                .globalBucketNamespace(true)
                .regionRedirect(false)
                .lifecycleSweepEnabled(false)
                .lifecycleSweepIntervalSeconds(300)
                .restoreCompletionDelaySeconds(30L)
                .build();
        S3Config copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.getDefaultPresignExpirySeconds()).isEqualTo(7200);
        assertThat(copy.isEnforceAuth()).isTrue();
        assertThat(copy.isGlobalBucketNamespace()).isTrue();
        assertThat(copy.isRegionRedirect()).isFalse();
        assertThat(copy.isLifecycleSweepEnabled()).isFalse();
        assertThat(copy.getLifecycleSweepIntervalSeconds()).isEqualTo(300);
        assertThat(copy.getRestoreCompletionDelaySeconds()).isEqualTo(30L);
    }

}
