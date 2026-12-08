package io.floci.testcontainers.config.services;

import org.testcontainers.containers.Container;

/**
 * Configuration for RDS-specific container settings.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * RdsConfig config = RdsConfig.builder()
 *     .enabled(true)
 *     .mock(true)
 *     .proxyPortRange(7000, 100)
 *     .defaultPostgresImage("postgres:16-alpine")
 *     .build();
 * }</pre>
 */
public class RdsConfig extends AbstractServiceConfig<RdsConfig.Builder> {

    private static final boolean DEFAULT_MOCK = false;
    private static final int DEFAULT_PROXY_BASE_PORT = 7000;
    private static final int DEFAULT_PROXY_PORTS_COUNT = 10;
    private static final String DEFAULT_DEFAULT_SQL_SERVER_IMAGE = "mcr.microsoft.com/mssql/server:2022-latest";
    private static final boolean DEFAULT_IAM_TOKEN_ENDPOINT_BINDING = true;
    private static final int DEFAULT_PROXY_HANDSHAKE_TIMEOUT_MILLIS = 10000;
    private static final int DEFAULT_PROXY_BACKEND_CONNECT_TIMEOUT_MILLIS = 5000;
    private static final int DEFAULT_PROXY_MAX_CONNECTIONS = 100;
    private static final boolean DEFAULT_AURORA_AUTO_PAUSE_ENABLED = true;
    private static final int DEFAULT_AURORA_RESUME_DELAY_MILLIS = 0;
    private static final String DEFAULT_EXPORT_STAGING_BUCKET = "floci-rds-export-staging";
    private static final boolean DEFAULT_ADVERTISE_REQUESTED_PORT = false;
    private static final boolean DEFAULT_ENDPOINTS_IN_VPC = false;

    private final boolean mock;
    private final int proxyBasePort;
    private final int proxyPortsCount;
    private final String defaultPostgresImage;
    private final String defaultMysqlImage;
    private final String defaultMariadbImage;
    private final String dockerNetwork;
    private final String endpointHost;
    private final String defaultSqlServerImage;
    private final boolean iamTokenEndpointBinding;
    private final int proxyHandshakeTimeoutMillis;
    private final int proxyBackendConnectTimeoutMillis;
    private final int proxyMaxConnections;
    private final boolean auroraAutoPauseEnabled;
    private final int auroraResumeDelayMillis;
    private final String exportStagingBucket;
    private final boolean advertiseRequestedPort;
    private final boolean endpointsInVpc;

    private RdsConfig(Builder builder) {
        super(builder);
        this.mock = builder.mock;
        this.proxyBasePort = builder.proxyBasePort;
        this.proxyPortsCount = builder.proxyPortsCount;
        this.defaultPostgresImage = builder.defaultPostgresImage;
        this.defaultMysqlImage = builder.defaultMysqlImage;
        this.defaultMariadbImage = builder.defaultMariadbImage;
        this.dockerNetwork = builder.dockerNetwork;
        this.endpointHost = builder.endpointHost;
        this.defaultSqlServerImage = builder.defaultSqlServerImage;
        this.iamTokenEndpointBinding = builder.iamTokenEndpointBinding;
        this.proxyHandshakeTimeoutMillis = builder.proxyHandshakeTimeoutMillis;
        this.proxyBackendConnectTimeoutMillis = builder.proxyBackendConnectTimeoutMillis;
        this.proxyMaxConnections = builder.proxyMaxConnections;
        this.auroraAutoPauseEnabled = builder.auroraAutoPauseEnabled;
        this.auroraResumeDelayMillis = builder.auroraResumeDelayMillis;
        this.exportStagingBucket = builder.exportStagingBucket;
        this.advertiseRequestedPort = builder.advertiseRequestedPort;
        this.endpointsInVpc = builder.endpointsInVpc;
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
     * Returns whether DB clusters and instances are created instantly without a real Docker
     * container or auth proxy (API/metadata only). Useful for CI and environments without
     * access to the Docker socket.
     *
     * @return {@code true} if mock mode is enabled
     */
    public boolean isMock() {
        return mock;
    }

    /**
     * Returns the base port for the RDS proxy port range.
     *
     * @return the base port
     */
    public int getProxyBasePort() {
        return proxyBasePort;
    }

    /**
     * Returns the number of ports allocated for the RDS proxy, starting from {@link #getProxyBasePort()}.
     *
     * @return the number of proxy ports
     */
    public int getProxyPortsCount() {
        return proxyPortsCount;
    }

    /**
     * Returns the maximum port for the RDS proxy port range.
     *
     * @return the maximum port
     */
    public int getProxyMaxPort() {
        return proxyBasePort + proxyPortsCount - 1;
    }

    /**
     * Returns the default Docker image used for PostgreSQL RDS instances, or {@code null} if not
     * set, in which case Floci uses its own configured default image.
     *
     * @return the PostgreSQL image name, or {@code null}
     */
    public String getDefaultPostgresImage() {
        return defaultPostgresImage;
    }

    /**
     * Returns the default Docker image used for MySQL RDS instances, or {@code null} if not set,
     * in which case Floci uses its own configured default image.
     *
     * @return the MySQL image name, or {@code null}
     */
    public String getDefaultMysqlImage() {
        return defaultMysqlImage;
    }

    /**
     * Returns the default Docker image used for MariaDB RDS instances, or {@code null} if not
     * set, in which case Floci uses its own configured default image.
     *
     * @return the MariaDB image name, or {@code null}
     */
    public String getDefaultMariadbImage() {
        return defaultMariadbImage;
    }

    /**
     * Returns the Docker network used for RDS database containers, or {@code null} if not set.
     *
     * @return the Docker network name, or {@code null}
     */
    public String getDockerNetwork() {
        return dockerNetwork;
    }

    /**
     * Returns the hostname advertised for RDS endpoints, or {@code null} if not set. When not
     * set, the container falls back to its Docker host so that clients can reach the mapped
     * proxy ports.
     *
     * @return the endpoint host, or {@code null}
     */
    public String getEndpointHost() {
        return endpointHost;
    }

    /**
     * Returns the Docker image used for SQL Server instances when no override is configured.
     *
     * @return the Docker image used for SQL Server instances when no override is configured
     */
    public String getDefaultSqlServerImage() {
        return defaultSqlServerImage;
    }

    /**
     * Returns whether a PostgreSQL IAM auth token must have been generated for the endpoint the instance
     * publishes.
     *
     * <p>The token must match the published hostname, port and region, as on RDS. Turn it off when clients
     * generate tokens for a container name or DNS alias the endpoint does not publish. MySQL and MariaDB
     * always require it.
     *
     * @return whether a PostgreSQL IAM auth token must have been generated for the endpoint the instance publishes
     */
    public boolean isIamTokenEndpointBinding() {
        return iamTokenEndpointBinding;
    }

    /**
     * Returns how long, in milliseconds, a client has to complete the startup/auth handshake with the
     * per-instance auth proxy.
     *
     * @return how long, in milliseconds, a client has to complete the startup/auth handshake with the per-instance auth proxy
     */
    public int getProxyHandshakeTimeoutMillis() {
        return proxyHandshakeTimeoutMillis;
    }

    /**
     * Returns how long, in milliseconds, a backend connect attempt of the per-instance auth proxy may take.
     *
     * @return how long, in milliseconds, a backend connect attempt of the per-instance auth proxy may take
     */
    public int getProxyBackendConnectTimeoutMillis() {
        return proxyBackendConnectTimeoutMillis;
    }

    /**
     * Returns how many concurrent connections the per-instance auth proxy accepts before refusing new ones.
     *
     * @return how many concurrent connections the per-instance auth proxy accepts before refusing new ones
     */
    public int getProxyMaxConnections() {
        return proxyMaxConnections;
    }

    /**
     * Returns whether an Aurora Serverless v2 cluster with {@code MinCapacity} 0 pauses its container after
     * {@code SecondsUntilAutoPause} without connections, as Aurora does.
     *
     * @return whether an Aurora Serverless v2 cluster with {@code MinCapacity} 0 pauses its container after {@code SecondsUntilAutoPause} without connections, as Aurora does
     */
    public boolean isAuroraAutoPauseEnabled() {
        return auroraAutoPauseEnabled;
    }

    /**
     * Returns how long, in milliseconds, the first connection to an auto-paused Aurora cluster is held while
     * it resumes.
     *
     * <p>Aurora takes about 15 seconds; 0 resumes at once.
     *
     * @return how long, in milliseconds, the first connection to an auto-paused Aurora cluster is held while it resumes
     */
    public int getAuroraResumeDelayMillis() {
        return auroraResumeDelayMillis;
    }

    /**
     * Returns the S3 bucket a DB snapshot export stages each table's rows and Parquet in, before the finished Parquet is written to the export's own bucket.
     *
     * <p>Floci creates it on first use if it doesn't exist.
     *
     * @return the S3 bucket a DB snapshot export stages each table's rows and Parquet in, before the finished Parquet is written to the export's own bucket
     */
    public String getExportStagingBucket() {
        return exportStagingBucket;
    }

    /**
     * Returns whether Describe* reports the Port a client requested instead of the proxy port.
     *
     * @return {@code true} if the requested port is advertised
     */
    public boolean isAdvertiseRequestedPort() {
        return advertiseRequestedPort;
    }

    /**
     * Returns whether DB instances, clusters and proxies in a Docker-backed VPC are served at their own addresses there.
     *
     * @return {@code true} if endpoints are served in their VPC
     */
    public boolean isEndpointsInVpc() {
        return endpointsInVpc;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_SERVICES_RDS_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_SERVICES_RDS_MOCK", String.valueOf(mock));
            container.withEnv("FLOCI_SERVICES_RDS_PROXY_BASE_PORT", String.valueOf(proxyBasePort));
            container.withEnv("FLOCI_SERVICES_RDS_PROXY_MAX_PORT", String.valueOf(getProxyMaxPort()));

            if (defaultPostgresImage != null) {
                container.withEnv("FLOCI_SERVICES_RDS_DEFAULT_POSTGRES_IMAGE", defaultPostgresImage);
            }
            if (defaultMysqlImage != null) {
                container.withEnv("FLOCI_SERVICES_RDS_DEFAULT_MYSQL_IMAGE", defaultMysqlImage);
            }
            if (defaultMariadbImage != null) {
                container.withEnv("FLOCI_SERVICES_RDS_DEFAULT_MARIADB_IMAGE", defaultMariadbImage);
            }
            if (dockerNetwork != null) {
                container.withEnv("FLOCI_SERVICES_RDS_DOCKER_NETWORK", dockerNetwork);
            }
            // RDS clients connect to the endpoint returned by the AWS API, so it must point at
            // a host that Testcontainers clients can actually reach. Use the caller-provided
            // value when set, otherwise fall back to the Docker host that publishes the mapped
            // proxy ports.
            container.withEnv("FLOCI_SERVICES_RDS_ENDPOINT_HOST",
                    endpointHost != null ? endpointHost : container.getHost());

            container.withEnv("FLOCI_SERVICES_RDS_DEFAULT_SQL_SERVER_IMAGE", defaultSqlServerImage);
            container.withEnv("FLOCI_SERVICES_RDS_IAM_TOKEN_ENDPOINT_BINDING", String.valueOf(iamTokenEndpointBinding));
            container.withEnv("FLOCI_SERVICES_RDS_PROXY_HANDSHAKE_TIMEOUT_MILLIS", String.valueOf(proxyHandshakeTimeoutMillis));
            container.withEnv("FLOCI_SERVICES_RDS_PROXY_BACKEND_CONNECT_TIMEOUT_MILLIS", String.valueOf(proxyBackendConnectTimeoutMillis));
            container.withEnv("FLOCI_SERVICES_RDS_PROXY_MAX_CONNECTIONS", String.valueOf(proxyMaxConnections));
            container.withEnv("FLOCI_SERVICES_RDS_AURORA_AUTO_PAUSE_ENABLED", String.valueOf(auroraAutoPauseEnabled));
            container.withEnv("FLOCI_SERVICES_RDS_AURORA_RESUME_DELAY_MILLIS", String.valueOf(auroraResumeDelayMillis));
            container.withEnv("FLOCI_SERVICES_RDS_EXPORT_STAGING_BUCKET", exportStagingBucket);
            container.withEnv("FLOCI_SERVICES_RDS_ADVERTISE_REQUESTED_PORT", String.valueOf(advertiseRequestedPort));
            container.withEnv("FLOCI_SERVICES_RDS_ENDPOINTS_IN_VPC", String.valueOf(endpointsInVpc));
        }
    }

    @Override
    public void applyExposedPortsToContainer(Container<?> container) {
        if (isEnabled()) {
            // Expose ports of RDS to make them accessible by the user
            for (int port = proxyBasePort; port <= getProxyMaxPort(); port++) {
                container.addExposedPorts(port);
            }
        }
    }

    @Override
    public boolean requiresDockerSocket() {
        return isEnabled() && !mock;
    }

    /**
     * Builder for {@link RdsConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, RdsConfig> {

        private boolean mock = DEFAULT_MOCK;
        private int proxyBasePort = DEFAULT_PROXY_BASE_PORT;
        private int proxyPortsCount = DEFAULT_PROXY_PORTS_COUNT;
        private String defaultPostgresImage;
        private String defaultMysqlImage;
        private String defaultMariadbImage;
        private String dockerNetwork;
        private String endpointHost;
        private String defaultSqlServerImage = DEFAULT_DEFAULT_SQL_SERVER_IMAGE;
        private boolean iamTokenEndpointBinding = DEFAULT_IAM_TOKEN_ENDPOINT_BINDING;
        private int proxyHandshakeTimeoutMillis = DEFAULT_PROXY_HANDSHAKE_TIMEOUT_MILLIS;
        private int proxyBackendConnectTimeoutMillis = DEFAULT_PROXY_BACKEND_CONNECT_TIMEOUT_MILLIS;
        private int proxyMaxConnections = DEFAULT_PROXY_MAX_CONNECTIONS;
        private boolean auroraAutoPauseEnabled = DEFAULT_AURORA_AUTO_PAUSE_ENABLED;
        private int auroraResumeDelayMillis = DEFAULT_AURORA_RESUME_DELAY_MILLIS;
        private String exportStagingBucket = DEFAULT_EXPORT_STAGING_BUCKET;
        private boolean advertiseRequestedPort = DEFAULT_ADVERTISE_REQUESTED_PORT;
        private boolean endpointsInVpc = DEFAULT_ENDPOINTS_IN_VPC;

        private Builder() {
            // Allow instantiation only via RdsConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link RdsConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(RdsConfig instance) {
            super(instance);
            this.mock = instance.isMock();
            this.proxyBasePort = instance.getProxyBasePort();
            this.proxyPortsCount = instance.getProxyPortsCount();
            this.defaultPostgresImage = instance.getDefaultPostgresImage();
            this.defaultMysqlImage = instance.getDefaultMysqlImage();
            this.defaultMariadbImage = instance.getDefaultMariadbImage();
            this.dockerNetwork = instance.getDockerNetwork();
            this.endpointHost = instance.getEndpointHost();
            this.defaultSqlServerImage = instance.getDefaultSqlServerImage();
            this.iamTokenEndpointBinding = instance.isIamTokenEndpointBinding();
            this.proxyHandshakeTimeoutMillis = instance.getProxyHandshakeTimeoutMillis();
            this.proxyBackendConnectTimeoutMillis = instance.getProxyBackendConnectTimeoutMillis();
            this.proxyMaxConnections = instance.getProxyMaxConnections();
            this.auroraAutoPauseEnabled = instance.isAuroraAutoPauseEnabled();
            this.auroraResumeDelayMillis = instance.getAuroraResumeDelayMillis();
            this.exportStagingBucket = instance.getExportStagingBucket();
            this.advertiseRequestedPort = instance.isAdvertiseRequestedPort();
            this.endpointsInVpc = instance.isEndpointsInVpc();
        }

        /**
         * Sets whether DB clusters and instances are created instantly without a real Docker
         * container or auth proxy (API/metadata only). Useful for CI and environments without
         * access to the Docker socket.
         *
         * @param mock {@code true} to enable mock mode (default {@value DEFAULT_MOCK})
         * @return this builder
         */
        public Builder mock(boolean mock) {
            this.mock = mock;
            return this;
        }

        /**
         * Sets the port range for the RDS proxy.
         *
         * @param basePort the base port (default {@value DEFAULT_PROXY_BASE_PORT})
         * @param amount   the amount of ports (default {@value DEFAULT_PROXY_PORTS_COUNT})
         * @return this builder
         */
        public Builder proxyPortRange(int basePort, int amount) {
            this.proxyBasePort = basePort;
            this.proxyPortsCount = amount;
            return this;
        }

        /**
         * Sets the default Docker image for PostgreSQL RDS instances.
         *
         * @param defaultPostgresImage the image name, or {@code null} (the default) to use
         *                             Floci's own configured default image
         * @return this builder
         */
        public Builder defaultPostgresImage(String defaultPostgresImage) {
            this.defaultPostgresImage = defaultPostgresImage;
            return this;
        }

        /**
         * Sets the default Docker image for MySQL RDS instances.
         *
         * @param defaultMysqlImage the image name, or {@code null} (the default) to use
         *                          Floci's own configured default image
         * @return this builder
         */
        public Builder defaultMysqlImage(String defaultMysqlImage) {
            this.defaultMysqlImage = defaultMysqlImage;
            return this;
        }

        /**
         * Sets the default Docker image for MariaDB RDS instances.
         *
         * @param defaultMariadbImage the image name, or {@code null} (the default) to use
         *                            Floci's own configured default image
         * @return this builder
         */
        public Builder defaultMariadbImage(String defaultMariadbImage) {
            this.defaultMariadbImage = defaultMariadbImage;
            return this;
        }

        /**
         * Sets the Docker network that RDS database containers should join.
         *
         * @param dockerNetwork the network name, or {@code null} to use the default bridge
         * @return this builder
         */
        public Builder dockerNetwork(String dockerNetwork) {
            this.dockerNetwork = dockerNetwork;
            return this;
        }

        /**
         * Sets the hostname advertised for RDS endpoints. When {@code null}, the container
         * advertises its Docker host so that clients can reach the mapped proxy ports.
         *
         * @param endpointHost the endpoint host, or {@code null} to use the container's Docker host
         * @return this builder
         */
        public Builder endpointHost(String endpointHost) {
            this.endpointHost = endpointHost;
            return this;
        }

        /**
         * Sets the Docker image used for SQL Server instances when no override is configured.
         *
         * @param defaultSqlServerImage the Docker image used for SQL Server instances when no override is configured (default {@value DEFAULT_DEFAULT_SQL_SERVER_IMAGE})
         * @return this builder
         */
        public Builder defaultSqlServerImage(String defaultSqlServerImage) {
            this.defaultSqlServerImage = defaultSqlServerImage;
            return this;
        }

        /**
         * Sets whether a PostgreSQL IAM auth token must have been generated for the endpoint the instance
         * publishes.
         *
         * <p>The token must match the published hostname, port and region, as on RDS. Turn it off when
         * clients generate tokens for a container name or DNS alias the endpoint does not publish. MySQL and
         * MariaDB always require it.
         *
         * @param iamTokenEndpointBinding whether a PostgreSQL IAM auth token must have been generated for the endpoint the instance publishes (default {@value DEFAULT_IAM_TOKEN_ENDPOINT_BINDING})
         * @return this builder
         */
        public Builder iamTokenEndpointBinding(boolean iamTokenEndpointBinding) {
            this.iamTokenEndpointBinding = iamTokenEndpointBinding;
            return this;
        }

        /**
         * Sets how long, in milliseconds, a client has to complete the startup/auth handshake with the
         * per-instance auth proxy.
         *
         * @param proxyHandshakeTimeoutMillis how long, in milliseconds, a client has to complete the startup/auth handshake with the per-instance auth proxy (default {@value DEFAULT_PROXY_HANDSHAKE_TIMEOUT_MILLIS})
         * @return this builder
         */
        public Builder proxyHandshakeTimeoutMillis(int proxyHandshakeTimeoutMillis) {
            this.proxyHandshakeTimeoutMillis = proxyHandshakeTimeoutMillis;
            return this;
        }

        /**
         * Sets how long, in milliseconds, a backend connect attempt of the per-instance auth proxy may take.
         *
         * @param proxyBackendConnectTimeoutMillis how long, in milliseconds, a backend connect attempt of the per-instance auth proxy may take (default {@value DEFAULT_PROXY_BACKEND_CONNECT_TIMEOUT_MILLIS})
         * @return this builder
         */
        public Builder proxyBackendConnectTimeoutMillis(int proxyBackendConnectTimeoutMillis) {
            this.proxyBackendConnectTimeoutMillis = proxyBackendConnectTimeoutMillis;
            return this;
        }

        /**
         * Sets how many concurrent connections the per-instance auth proxy accepts before refusing new ones.
         *
         * @param proxyMaxConnections how many concurrent connections the per-instance auth proxy accepts before refusing new ones (default {@value DEFAULT_PROXY_MAX_CONNECTIONS})
         * @return this builder
         */
        public Builder proxyMaxConnections(int proxyMaxConnections) {
            this.proxyMaxConnections = proxyMaxConnections;
            return this;
        }

        /**
         * Sets whether an Aurora Serverless v2 cluster with {@code MinCapacity} 0 pauses its container after
         * {@code SecondsUntilAutoPause} without connections, as Aurora does.
         *
         * @param auroraAutoPauseEnabled whether an Aurora Serverless v2 cluster with {@code MinCapacity} 0 pauses its container after {@code SecondsUntilAutoPause} without connections, as Aurora does (default {@value DEFAULT_AURORA_AUTO_PAUSE_ENABLED})
         * @return this builder
         */
        public Builder auroraAutoPauseEnabled(boolean auroraAutoPauseEnabled) {
            this.auroraAutoPauseEnabled = auroraAutoPauseEnabled;
            return this;
        }

        /**
         * Sets how long, in milliseconds, the first connection to an auto-paused Aurora cluster is held while
         * it resumes.
         *
         * <p>Aurora takes about 15 seconds; 0 resumes at once.
         *
         * @param auroraResumeDelayMillis how long, in milliseconds, the first connection to an auto-paused Aurora cluster is held while it resumes (default {@value DEFAULT_AURORA_RESUME_DELAY_MILLIS})
         * @return this builder
         */
        public Builder auroraResumeDelayMillis(int auroraResumeDelayMillis) {
            this.auroraResumeDelayMillis = auroraResumeDelayMillis;
            return this;
        }

        /**
         * Sets the S3 bucket a DB snapshot export stages each table's rows and Parquet in, before the finished Parquet is written to the export's own bucket.
         *
         * <p>Floci creates it on first use if it doesn't exist.
         *
         * @param exportStagingBucket the S3 bucket a DB snapshot export stages each table's rows and Parquet in, before the finished Parquet is written to the export's own bucket (default {@value DEFAULT_EXPORT_STAGING_BUCKET})
         * @return this builder
         */
        public Builder exportStagingBucket(String exportStagingBucket) {
            this.exportStagingBucket = exportStagingBucket;
            return this;
        }

        /**
         * Sets whether Describe* reports the Port a client requested instead of the proxy port. The proxy still
         * listens in the proxy port range; connect there.
         *
         * @param advertiseRequestedPort {@code true} to advertise the requested port (default {@value DEFAULT_ADVERTISE_REQUESTED_PORT})
         * @return this builder
         */
        public Builder advertiseRequestedPort(boolean advertiseRequestedPort) {
            this.advertiseRequestedPort = advertiseRequestedPort;
            return this;
        }

        /**
         * Sets whether a DB instance in a subnet with a Docker-backed VPC network gets its own address there and
         * serves the Port it was created with, or its engine's default, under the endpoint name RDS gives it, which
         * Floci's DNS server answers. A DB cluster's instances serve its port the same way, and its cluster, reader and
         * custom endpoint names resolve to them; a DB proxy's endpoints serve its engine family's port at their own
         * addresses. When off, every endpoint is Floci's address and a proxy port.
         *
         * @param endpointsInVpc {@code true} to serve endpoints in their VPC (default {@value DEFAULT_ENDPOINTS_IN_VPC})
         * @return this builder
         */
        public Builder endpointsInVpc(boolean endpointsInVpc) {
            this.endpointsInVpc = endpointsInVpc;
            return this;
        }

        /**
         * Creates an immutable {@link RdsConfig} from this builder.
         *
         * @return the RDS configuration
         */
        @Override
        public RdsConfig build() {
            return new RdsConfig(this);
        }
    }
}
