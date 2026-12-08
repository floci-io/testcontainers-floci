package io.floci.testcontainers.oci.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.core.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class RedisConfigTest {

    @Test
    void shouldApplyDefaultRedisConfig() {
        RedisConfig config = RedisConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.isMock()).isFalse();
        assertThat(config.getValkeyImage()).isEqualTo("valkey/valkey:{version}-alpine");
        assertThat(config.getRedisImage()).isEqualTo("redis:{version}-alpine");
        assertThat(config.getBasePort()).isEqualTo(6379);
        assertThat(config.getPortsCount()).isEqualTo(10);
        assertThat(config.getMaxPort()).isEqualTo(6388);
        assertThat(config.getReadyTimeoutSeconds()).isEqualTo(60);
    }

    @Test
    void shouldApplyCustomRedisConfig() {
        RedisConfig config = RedisConfig.builder()
                .enabled(false)
                .mock(true)
                .valkeyImage("valkey/valkey:{version}")
                .redisImage("redis:{version}")
                .portRange(16379, 5)
                .readyTimeoutSeconds(30)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.isMock()).isTrue();
        assertThat(config.getValkeyImage()).isEqualTo("valkey/valkey:{version}");
        assertThat(config.getRedisImage()).isEqualTo("redis:{version}");
        assertThat(config.getBasePort()).isEqualTo(16379);
        assertThat(config.getPortsCount()).isEqualTo(5);
        assertThat(config.getMaxPort()).isEqualTo(16383);
        assertThat(config.getReadyTimeoutSeconds()).isEqualTo(30);
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        RedisConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_REDIS_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_REDIS_MOCK", "false")
                .containsEntry("FLOCI_OCI_SERVICES_REDIS_VALKEY_IMAGE", "valkey/valkey:{version}-alpine")
                .containsEntry("FLOCI_OCI_SERVICES_REDIS_REDIS_IMAGE", "redis:{version}-alpine")
                .containsEntry("FLOCI_OCI_SERVICES_REDIS_BASE_PORT", "6379")
                .containsEntry("FLOCI_OCI_SERVICES_REDIS_MAX_PORT", "6388")
                .containsEntry("FLOCI_OCI_SERVICES_REDIS_READY_TIMEOUT_SECONDS", "60");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        RedisConfig.builder()
                .mock(true)
                .valkeyImage("valkey/valkey:{version}")
                .redisImage("redis:{version}")
                .portRange(16379, 5)
                .readyTimeoutSeconds(30)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_REDIS_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_REDIS_MOCK", "true")
                .containsEntry("FLOCI_OCI_SERVICES_REDIS_VALKEY_IMAGE", "valkey/valkey:{version}")
                .containsEntry("FLOCI_OCI_SERVICES_REDIS_REDIS_IMAGE", "redis:{version}")
                .containsEntry("FLOCI_OCI_SERVICES_REDIS_BASE_PORT", "16379")
                .containsEntry("FLOCI_OCI_SERVICES_REDIS_MAX_PORT", "16383")
                .containsEntry("FLOCI_OCI_SERVICES_REDIS_READY_TIMEOUT_SECONDS", "30");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        RedisConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_REDIS_ENABLED", "false")
                .doesNotContainKey("FLOCI_OCI_SERVICES_REDIS_MOCK")
                .doesNotContainKey("FLOCI_OCI_SERVICES_REDIS_VALKEY_IMAGE")
                .doesNotContainKey("FLOCI_OCI_SERVICES_REDIS_REDIS_IMAGE")
                .doesNotContainKey("FLOCI_OCI_SERVICES_REDIS_BASE_PORT")
                .doesNotContainKey("FLOCI_OCI_SERVICES_REDIS_MAX_PORT")
                .doesNotContainKey("FLOCI_OCI_SERVICES_REDIS_READY_TIMEOUT_SECONDS");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        RedisConfig config = RedisConfig.builder()
                .enabled(false)
                .mock(true)
                .valkeyImage("valkey/valkey:{version}")
                .redisImage("redis:{version}")
                .portRange(16379, 5)
                .readyTimeoutSeconds(30)
                .build();
        RedisConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.isMock()).isTrue();
        assertThat(copy.getValkeyImage()).isEqualTo("valkey/valkey:{version}");
        assertThat(copy.getRedisImage()).isEqualTo("redis:{version}");
        assertThat(copy.getBasePort()).isEqualTo(16379);
        assertThat(copy.getPortsCount()).isEqualTo(5);
        assertThat(copy.getMaxPort()).isEqualTo(16383);
        assertThat(copy.getReadyTimeoutSeconds()).isEqualTo(30);
    }

    @Test
    void shouldRequireDockerSocketWhileEnabledAndNotMocked() {
        assertThat(RedisConfig.builder().mock(false).build().requiresDockerSocket()).isTrue();
        assertThat(RedisConfig.builder().mock(true).build().requiresDockerSocket()).isFalse();
        assertThat(RedisConfig.builder().enabled(false).mock(false).build().requiresDockerSocket()).isFalse();
    }
}
