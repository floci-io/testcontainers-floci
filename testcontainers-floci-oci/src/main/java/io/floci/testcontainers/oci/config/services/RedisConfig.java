package io.floci.testcontainers.oci.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for OCI Cache (Redis and Valkey) of Floci OCI.
 *
 * <p>Each OCI Cache cluster is backed by its own Valkey or Redis container that Floci OCI starts as a sibling container
 * and publishes on the Docker host, one host port per cluster. A cluster stays {@code CREATING} until it answers {@code
 * PING}. In {@code mock} mode no container is started: clusters are management-plane only and become {@code ACTIVE} at
 * once.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * RedisConfig config = RedisConfig.builder()
 *     .mock(true)
 *     .valkeyImage("valkey/valkey:{version}")
 *     .redisImage("redis:{version}")
 *     .portRange(16379, 5)
 *     .readyTimeoutSeconds(30)
 *     .build();
 * }</pre>
 */
public class RedisConfig extends AbstractServiceConfig<RedisConfig.Builder> {

    private static final boolean DEFAULT_MOCK = false;
    private static final String DEFAULT_VALKEY_IMAGE = "valkey/valkey:{version}-alpine";
    private static final String DEFAULT_REDIS_IMAGE = "redis:{version}-alpine";
    private static final int DEFAULT_BASE_PORT = 6379;
    private static final int DEFAULT_PORTS_COUNT = 10;
    private static final int DEFAULT_READY_TIMEOUT_SECONDS = 60;

    private final boolean mock;
    private final String valkeyImage;
    private final String redisImage;
    private final int basePort;
    private final int portsCount;
    private final int readyTimeoutSeconds;

    private RedisConfig(Builder builder) {
        super(builder);
        this.mock = builder.mock;
        this.valkeyImage = builder.valkeyImage;
        this.redisImage = builder.redisImage;
        this.basePort = builder.basePort;
        this.portsCount = builder.portsCount;
        this.readyTimeoutSeconds = builder.readyTimeoutSeconds;
    }

    /**
     * Returns a new {@link Builder} for this configuration.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns a new {@link Builder} for this configuration, initialized with the current
     * values of this instance.
     *
     * @return a new builder pre-populated with this configuration's values
     */
    @Override
    public Builder toBuilder() {
        return new Builder(this);
    }

    /**
     * Returns whether no Docker container is started: OCI Cache clusters are management-plane only and become {@code
     * ACTIVE} at once.
     *
     * @return {@code true} if the service is mocked
     */
    public boolean isMock() {
        return mock;
    }

    /**
     * Returns the image of {@code VALKEY_*} clusters; {@code {version}} is replaced with {@code 7.2} or {@code 8.1}.
     *
     * @return the Docker image
     */
    public String getValkeyImage() {
        return valkeyImage;
    }

    /**
     * Returns the image of {@code REDIS_7_0} and {@code V7_0_5} clusters; {@code {version}} is replaced with {@code
     * 7.0} or {@code 7.0.5}.
     *
     * @return the Docker image
     */
    public String getRedisImage() {
        return redisImage;
    }

    /**
     * Returns the first port of the host port range the clusters' endpoints are published on (6379 being the port
     * clients assume).
     *
     * @return the base port
     */
    public int getBasePort() {
        return basePort;
    }

    /**
     * Returns the number of ports of the host port range the clusters' endpoints are published on (6379 being the port
     * clients assume), starting from {@link #getBasePort()}.
     *
     * @return the number of ports
     */
    public int getPortsCount() {
        return portsCount;
    }

    /**
     * Returns the last port of the host port range the clusters' endpoints are published on (6379 being the port
     * clients assume).
     *
     * @return the maximum port
     */
    public int getMaxPort() {
        return basePort + portsCount - 1;
    }

    /**
     * Returns how long a cluster may take to answer {@code PING} before it is marked {@code FAILED}.
     *
     * @return the timeout in seconds
     */
    public int getReadyTimeoutSeconds() {
        return readyTimeoutSeconds;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_OCI_SERVICES_REDIS_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_OCI_SERVICES_REDIS_MOCK", String.valueOf(mock));
            container.withEnv("FLOCI_OCI_SERVICES_REDIS_VALKEY_IMAGE", valkeyImage);
            container.withEnv("FLOCI_OCI_SERVICES_REDIS_REDIS_IMAGE", redisImage);
            container.withEnv("FLOCI_OCI_SERVICES_REDIS_BASE_PORT", String.valueOf(basePort));
            container.withEnv("FLOCI_OCI_SERVICES_REDIS_MAX_PORT", String.valueOf(getMaxPort()));
            container.withEnv("FLOCI_OCI_SERVICES_REDIS_READY_TIMEOUT_SECONDS", String.valueOf(readyTimeoutSeconds));
        }
    }

    @Override
    public boolean requiresDockerSocket() {
        return isEnabled() && !mock;
    }

    /**
     * Builder for {@link RedisConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, RedisConfig> {

        private boolean mock = DEFAULT_MOCK;
        private String valkeyImage = DEFAULT_VALKEY_IMAGE;
        private String redisImage = DEFAULT_REDIS_IMAGE;
        private int basePort = DEFAULT_BASE_PORT;
        private int portsCount = DEFAULT_PORTS_COUNT;
        private int readyTimeoutSeconds = DEFAULT_READY_TIMEOUT_SECONDS;

        private Builder() {
            // Allow instantiation only via RedisConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link RedisConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(RedisConfig instance) {
            super(instance);
            this.mock = instance.mock;
            this.valkeyImage = instance.valkeyImage;
            this.redisImage = instance.redisImage;
            this.basePort = instance.basePort;
            this.portsCount = instance.portsCount;
            this.readyTimeoutSeconds = instance.readyTimeoutSeconds;
        }

        /**
         * Sets whether no Docker container is started: OCI Cache clusters are management-plane only and become {@code
         * ACTIVE} at once. Useful for tests without Docker.
         *
         * @param mock {@code true} to mock the service without Docker (default {@value DEFAULT_MOCK})
         * @return this builder
         */
        public Builder mock(boolean mock) {
            this.mock = mock;
            return this;
        }

        /**
         * Sets the image of {@code VALKEY_*} clusters; {@code {version}} is replaced with {@code 7.2} or {@code 8.1}.
         *
         * @param valkeyImage the Docker image (default {@value DEFAULT_VALKEY_IMAGE})
         * @return this builder
         */
        public Builder valkeyImage(String valkeyImage) {
            this.valkeyImage = valkeyImage;
            return this;
        }

        /**
         * Sets the image of {@code REDIS_7_0} and {@code V7_0_5} clusters; {@code {version}} is replaced with {@code
         * 7.0} or {@code 7.0.5}.
         *
         * @param redisImage the Docker image (default {@value DEFAULT_REDIS_IMAGE})
         * @return this builder
         */
        public Builder redisImage(String redisImage) {
            this.redisImage = redisImage;
            return this;
        }

        /**
         * Sets the host port range the clusters' endpoints are published on (6379 being the port clients assume), one
         * port per cluster. Floci itself allows 6379-6478; this module defaults to 10 ports, i.e. 10 concurrent
         * clusters.
         *
         * @param basePort the first port of the range (default {@value DEFAULT_BASE_PORT})
         * @param amount   the number of ports in the range (default {@value DEFAULT_PORTS_COUNT})
         * @return this builder
         */
        public Builder portRange(int basePort, int amount) {
            this.basePort = basePort;
            this.portsCount = amount;
            return this;
        }

        /**
         * Sets how long a cluster may take to answer {@code PING} before it is marked {@code FAILED}. Not applicable in
         * {@code mock} mode.
         *
         * @param readyTimeoutSeconds the timeout in seconds (default {@value DEFAULT_READY_TIMEOUT_SECONDS})
         * @return this builder
         */
        public Builder readyTimeoutSeconds(int readyTimeoutSeconds) {
            this.readyTimeoutSeconds = readyTimeoutSeconds;
            return this;
        }

        /**
         * Creates an immutable {@link RedisConfig} from this builder.
         *
         * @return the OCI Cache (Redis and Valkey) configuration
         */
        @Override
        public RedisConfig build() {
            return new RedisConfig(this);
        }
    }
}
