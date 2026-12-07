package io.floci.testcontainers.oci.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for OCI Autonomous Database of Floci OCI.
 *
 * <p>Each Autonomous Database runs in its own Autonomous Database Free container (an image of about 12 GB, about 4 GB
 * of memory per database) that Floci OCI starts as a sibling container and publishes on the Docker host, one host port
 * per database for its mTLS listener. In {@code mock} mode no container is started: databases are management-plane only
 * and become {@code AVAILABLE} at once, which is what most tests want.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * DatabaseConfig config = DatabaseConfig.builder()
 *     .mock(true)
 *     .image("container-registry.oracle.com/database/adb-free:latest")
 *     .portRange(21522, 5)
 *     .readyTimeoutSeconds(300)
 *     .build();
 * }</pre>
 */
public class DatabaseConfig extends AbstractServiceConfig<DatabaseConfig.Builder> {

    private static final boolean DEFAULT_MOCK = false;
    private static final String DEFAULT_IMAGE = "container-registry.oracle.com/database/adb-free:latest-26ai";
    private static final int DEFAULT_BASE_PORT = 11522;
    private static final int DEFAULT_PORTS_COUNT = 10;
    private static final int DEFAULT_READY_TIMEOUT_SECONDS = 600;

    private final boolean mock;
    private final String image;
    private final int basePort;
    private final int portsCount;
    private final int readyTimeoutSeconds;

    private DatabaseConfig(Builder builder) {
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
     * Returns whether no Docker container is started: Autonomous Databases are management-plane only and become {@code
     * AVAILABLE} at once.
     *
     * @return {@code true} if the service is mocked
     */
    public boolean isMock() {
        return mock;
    }

    /**
     * Returns the Autonomous Database Free image each real database runs.
     *
     * @return the Docker image
     */
    public String getImage() {
        return image;
    }

    /**
     * Returns the first port of the host port range the databases' mTLS listeners are published on.
     *
     * @return the base port
     */
    public int getBasePort() {
        return basePort;
    }

    /**
     * Returns the number of ports of the host port range the databases' mTLS listeners are published on, starting from
     * {@link #getBasePort()}.
     *
     * @return the number of ports
     */
    public int getPortsCount() {
        return portsCount;
    }

    /**
     * Returns the last port of the host port range the databases' mTLS listeners are published on.
     *
     * @return the maximum port
     */
    public int getMaxPort() {
        return basePort + portsCount - 1;
    }

    /**
     * Returns how long a database may take to become healthy before it is marked {@code UNAVAILABLE}.
     *
     * @return the timeout in seconds
     */
    public int getReadyTimeoutSeconds() {
        return readyTimeoutSeconds;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_OCI_SERVICES_DATABASE_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_OCI_SERVICES_DATABASE_MOCK", String.valueOf(mock));
            container.withEnv("FLOCI_OCI_SERVICES_DATABASE_IMAGE", image);
            container.withEnv("FLOCI_OCI_SERVICES_DATABASE_BASE_PORT", String.valueOf(basePort));
            container.withEnv("FLOCI_OCI_SERVICES_DATABASE_MAX_PORT", String.valueOf(getMaxPort()));
            container.withEnv("FLOCI_OCI_SERVICES_DATABASE_READY_TIMEOUT_SECONDS", String.valueOf(readyTimeoutSeconds));
        }
    }

    @Override
    public boolean requiresDockerSocket() {
        return isEnabled() && !mock;
    }

    /**
     * Builder for {@link DatabaseConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, DatabaseConfig> {

        private boolean mock = DEFAULT_MOCK;
        private String image = DEFAULT_IMAGE;
        private int basePort = DEFAULT_BASE_PORT;
        private int portsCount = DEFAULT_PORTS_COUNT;
        private int readyTimeoutSeconds = DEFAULT_READY_TIMEOUT_SECONDS;

        private Builder() {
            // Allow instantiation only via DatabaseConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link DatabaseConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(DatabaseConfig instance) {
            super(instance);
            this.mock = instance.mock;
            this.image = instance.image;
            this.basePort = instance.basePort;
            this.portsCount = instance.portsCount;
            this.readyTimeoutSeconds = instance.readyTimeoutSeconds;
        }

        /**
         * Sets whether no Docker container is started: Autonomous Databases are management-plane only and become {@code
         * AVAILABLE} at once. Useful for tests without Docker.
         *
         * @param mock {@code true} to mock the service without Docker (default {@value DEFAULT_MOCK})
         * @return this builder
         */
        public Builder mock(boolean mock) {
            this.mock = mock;
            return this;
        }

        /**
         * Sets the Autonomous Database Free image each real database runs.
         *
         * @param image the Docker image (default {@value DEFAULT_IMAGE})
         * @return this builder
         */
        public Builder image(String image) {
            this.image = image;
            return this;
        }

        /**
         * Sets the host port range the databases' mTLS listeners are published on, one port per database. Floci itself
         * allows 11522-11621; this module defaults to 10 ports, i.e. 10 concurrent databases.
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
         * Sets how long a database may take to become healthy before it is marked {@code UNAVAILABLE}. Not applicable
         * in {@code mock} mode.
         *
         * @param readyTimeoutSeconds the timeout in seconds (default {@value DEFAULT_READY_TIMEOUT_SECONDS})
         * @return this builder
         */
        public Builder readyTimeoutSeconds(int readyTimeoutSeconds) {
            this.readyTimeoutSeconds = readyTimeoutSeconds;
            return this;
        }

        /**
         * Creates an immutable {@link DatabaseConfig} from this builder.
         *
         * @return the OCI Autonomous Database configuration
         */
        @Override
        public DatabaseConfig build() {
            return new DatabaseConfig(this);
        }
    }
}
