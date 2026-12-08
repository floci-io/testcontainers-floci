package io.floci.testcontainers.oci.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for OCI MySQL HeatWave of Floci OCI.
 *
 * <p>Each DB system is backed by its own MySQL container that Floci OCI starts as a sibling container and publishes on
 * the Docker host, one host port per DB system. A DB system stays {@code CREATING} until MySQL accepts connections. In
 * {@code mock} mode no container is started: DB systems are management-plane only and become {@code ACTIVE} at once.
 *
 * <p>While Floci OCI runs in a container, the DB system's endpoint is the MySQL container's name. Clients on the Docker
 * host (e.g. the test itself) need the published host port instead, which Floci OCI returns with {@code
 * FLOCI_OCI_DOCKER_ENDPOINT_MODE=published}.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * MysqlConfig config = MysqlConfig.builder()
 *     .mock(true)
 *     .image("mysql:{version}-oracle")
 *     .portRange(23306, 5)
 *     .readyTimeoutSeconds(60)
 *     .build();
 * }</pre>
 */
public class MysqlConfig extends AbstractServiceConfig<MysqlConfig.Builder> {

    private static final boolean DEFAULT_MOCK = false;
    private static final String DEFAULT_IMAGE = "mysql:{version}";
    private static final int DEFAULT_BASE_PORT = 13306;
    private static final int DEFAULT_PORTS_COUNT = 10;
    private static final int DEFAULT_READY_TIMEOUT_SECONDS = 180;

    private final boolean mock;
    private final String image;
    private final int basePort;
    private final int portsCount;
    private final int readyTimeoutSeconds;

    private MysqlConfig(Builder builder) {
        super(builder);
        this.mock = builder.mock;
        this.image = builder.image;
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
     * Returns whether no Docker container is started: DB systems are management-plane only and become {@code ACTIVE} at
     * once.
     *
     * @return {@code true} if the service is mocked
     */
    public boolean isMock() {
        return mock;
    }

    /**
     * Returns the MySQL image of the DB system containers; {@code {version}} is replaced with the DB system's {@code
     * mysqlVersion}, e.g. {@code 8.4.4}.
     *
     * @return the Docker image
     */
    public String getImage() {
        return image;
    }

    /**
     * Returns the first port of the host port range the DB systems' MySQL endpoints are published on.
     *
     * @return the base port
     */
    public int getBasePort() {
        return basePort;
    }

    /**
     * Returns the number of ports of the host port range the DB systems' MySQL endpoints are published on, starting
     * from {@link #getBasePort()}.
     *
     * @return the number of ports
     */
    public int getPortsCount() {
        return portsCount;
    }

    /**
     * Returns the last port of the host port range the DB systems' MySQL endpoints are published on.
     *
     * @return the maximum port
     */
    public int getMaxPort() {
        return basePort + portsCount - 1;
    }

    /**
     * Returns how long a DB system may take to start before it is marked {@code FAILED}.
     *
     * @return the timeout in seconds
     */
    public int getReadyTimeoutSeconds() {
        return readyTimeoutSeconds;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_OCI_SERVICES_MYSQL_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_OCI_SERVICES_MYSQL_MOCK", String.valueOf(mock));
            container.withEnv("FLOCI_OCI_SERVICES_MYSQL_IMAGE", image);
            container.withEnv("FLOCI_OCI_SERVICES_MYSQL_BASE_PORT", String.valueOf(basePort));
            container.withEnv("FLOCI_OCI_SERVICES_MYSQL_MAX_PORT", String.valueOf(getMaxPort()));
            container.withEnv("FLOCI_OCI_SERVICES_MYSQL_READY_TIMEOUT_SECONDS", String.valueOf(readyTimeoutSeconds));
        }
    }

    @Override
    public boolean requiresDockerSocket() {
        return isEnabled() && !mock;
    }

    /**
     * Builder for {@link MysqlConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, MysqlConfig> {

        private boolean mock = DEFAULT_MOCK;
        private String image = DEFAULT_IMAGE;
        private int basePort = DEFAULT_BASE_PORT;
        private int portsCount = DEFAULT_PORTS_COUNT;
        private int readyTimeoutSeconds = DEFAULT_READY_TIMEOUT_SECONDS;

        private Builder() {
            // Allow instantiation only via MysqlConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link MysqlConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(MysqlConfig instance) {
            super(instance);
            this.mock = instance.mock;
            this.image = instance.image;
            this.basePort = instance.basePort;
            this.portsCount = instance.portsCount;
            this.readyTimeoutSeconds = instance.readyTimeoutSeconds;
        }

        /**
         * Sets whether no Docker container is started: DB systems are management-plane only and become {@code ACTIVE}
         * at once. Useful for tests without Docker.
         *
         * @param mock {@code true} to mock the service without Docker (default {@value DEFAULT_MOCK})
         * @return this builder
         */
        public Builder mock(boolean mock) {
            this.mock = mock;
            return this;
        }

        /**
         * Sets the MySQL image of the DB system containers; {@code {version}} is replaced with the DB system's {@code
         * mysqlVersion}, e.g. {@code 8.4.4}.
         *
         * @param image the Docker image (default {@value DEFAULT_IMAGE})
         * @return this builder
         */
        public Builder image(String image) {
            this.image = image;
            return this;
        }

        /**
         * Sets the host port range the DB systems' MySQL endpoints are published on, one port per DB system. Floci
         * itself allows 13306-13405; this module defaults to 10 ports, i.e. 10 concurrent DB systems.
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
         * Sets how long a DB system may take to start before it is marked {@code FAILED}. Not applicable in {@code
         * mock} mode.
         *
         * @param readyTimeoutSeconds the timeout in seconds (default {@value DEFAULT_READY_TIMEOUT_SECONDS})
         * @return this builder
         */
        public Builder readyTimeoutSeconds(int readyTimeoutSeconds) {
            this.readyTimeoutSeconds = readyTimeoutSeconds;
            return this;
        }

        /**
         * Creates an immutable {@link MysqlConfig} from this builder.
         *
         * @return the OCI MySQL HeatWave configuration
         */
        @Override
        public MysqlConfig build() {
            return new MysqlConfig(this);
        }
    }
}
