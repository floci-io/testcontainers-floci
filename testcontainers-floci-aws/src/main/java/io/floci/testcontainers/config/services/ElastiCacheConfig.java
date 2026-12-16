package io.floci.testcontainers.config.services;

import org.testcontainers.containers.Container;

import java.util.Optional;

/**
 * Configuration for ElastiCache-specific container settings.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * ElastiCacheConfig config = ElastiCacheConfig.builder()
 *     .enabled(true)
 *     .proxyPortRange(6379, 20)
 *     .defaultImage("valkey/valkey:8")
 *     .build();
 * }</pre>
 */
public class ElastiCacheConfig extends AbstractServiceConfig<ElastiCacheConfig.Builder> {

    private static final int DEFAULT_PROXY_BASE_PORT = 6379;
    private static final int DEFAULT_PROXY_PORTS_COUNT = 10;
    private static final String DEFAULT_IMAGE = "valkey/valkey:8";
    private static final String DEFAULT_MEMCACHED_IMAGE = "memcached:1.6";
    private static final boolean DEFAULT_SHELL_LESS_BACKEND = false;
    private static final String DEFAULT_SHELL_LESS_BACKEND_DBFILENAME = "dump.rdb";

    private final int proxyBasePort;
    private final int proxyPortsCount;
    private final String defaultImage;
    private final String defaultMemcachedImage;
    private final boolean shellLessBackend;
    private final String shellLessBackendDbfilename;
    private final String dockerNetwork;
    private final String clusterAnnounceHostname;

    private ElastiCacheConfig(Builder builder) {
        super(builder);
        this.proxyBasePort = builder.proxyBasePort;
        this.proxyPortsCount = builder.proxyPortsCount;
        this.defaultImage = builder.defaultImage;
        this.defaultMemcachedImage = builder.defaultMemcachedImage;
        this.shellLessBackend = builder.shellLessBackend;
        this.shellLessBackendDbfilename = builder.shellLessBackendDbfilename;
        this.dockerNetwork = builder.dockerNetwork;
        this.clusterAnnounceHostname = builder.clusterAnnounceHostname;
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
     * Returns the base port for the ElastiCache proxy port range.
     *
     * @return the base port
     */
    public int getProxyBasePort() {
        return proxyBasePort;
    }

    /**
     * Returns the number of ports allocated for the ElastiCache proxy, starting from {@link #getProxyBasePort()}.
     *
     * @return the number of proxy ports
     */
    public int getProxyPortsCount() {
        return proxyPortsCount;
    }

    /**
     * Returns the maximum port for the ElastiCache proxy port range.
     *
     * @return the maximum port
     */
    public int getProxyMaxPort() {
        return proxyBasePort + proxyPortsCount - 1;
    }

    /**
     * Returns the default Docker image used for ElastiCache (Valkey) instances.
     *
     * @return the image name
     */
    public String getDefaultImage() {
        return defaultImage;
    }

    /**
     * Returns the default Docker image used for Memcached instances.
     *
     * @return the Memcached image name (default {@value DEFAULT_MEMCACHED_IMAGE})
     */
    public String getDefaultMemcachedImage() {
        return defaultMemcachedImage;
    }

    /**
     * Returns whether Redis and Valkey replication groups are started and snapshotted the way an image without a
     * shell and CLI needs.
     *
     * @return {@code true} if the shell-less backend path is used
     */
    public boolean isShellLessBackend() {
        return shellLessBackend;
    }

    /**
     * Returns the name of the snapshot file the server loads from its data directory at startup.
     *
     * @return the snapshot file name
     */
    public String getShellLessBackendDbfilename() {
        return shellLessBackendDbfilename;
    }

    /**
     * Returns the Docker network used for ElastiCache containers, or {@code null} if not set.
     *
     * @return the Docker network name, or {@code null}
     */
    public String getDockerNetwork() {
        return dockerNetwork;
    }

    /**
     * Returns the hostname that cluster-mode nodes announce in {@code MOVED}/{@code ASK} redirects
     * and cluster topology, and that is reported as the {@code ConfigurationEndpoint}.
     *
     * <p>Must resolve to Floci from every client location; set it when the main hostname only
     * resolves inside Floci's Docker network. {@link Optional#empty()} means the main hostname
     * is used.
     *
     * @return the cluster announce hostname, or {@link Optional#empty()} if not configured
     */
    public Optional<String> getClusterAnnounceHostname() {
        return Optional.ofNullable(clusterAnnounceHostname);
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_SERVICES_ELASTICACHE_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_SERVICES_ELASTICACHE_PROXY_BASE_PORT", String.valueOf(proxyBasePort));
            container.withEnv("FLOCI_SERVICES_ELASTICACHE_PROXY_MAX_PORT", String.valueOf(getProxyMaxPort()));
            container.withEnv("FLOCI_SERVICES_ELASTICACHE_DEFAULT_IMAGE", defaultImage);
            container.withEnv("FLOCI_SERVICES_ELASTICACHE_DEFAULT_MEMCACHED_IMAGE", defaultMemcachedImage);
            container.withEnv("FLOCI_SERVICES_ELASTICACHE_SHELL_LESS_BACKEND", String.valueOf(shellLessBackend));
            container.withEnv("FLOCI_SERVICES_ELASTICACHE_SHELL_LESS_BACKEND_DBFILENAME", shellLessBackendDbfilename);

            if (dockerNetwork != null) {
                container.withEnv("FLOCI_SERVICES_ELASTICACHE_DOCKER_NETWORK", dockerNetwork);
            }

            if (clusterAnnounceHostname != null) {
                container.withEnv("FLOCI_SERVICES_ELASTICACHE_CLUSTER_ANNOUNCE_HOSTNAME", clusterAnnounceHostname);
            }
        }
    }

    @Override
    public void applyExposedPortsToContainer(Container<?> container) {
        if (isEnabled()) {
            for (int port = proxyBasePort; port <= getProxyMaxPort(); port++) {
                container.addExposedPorts(port);
            }
        }
    }

    @Override
    public boolean requiresDockerSocket() {
        return isEnabled();
    }

    /**
     * Builder for {@link ElastiCacheConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, ElastiCacheConfig> {

        private int proxyBasePort = DEFAULT_PROXY_BASE_PORT;
        private int proxyPortsCount = DEFAULT_PROXY_PORTS_COUNT;
        private String defaultImage = DEFAULT_IMAGE;
        private String defaultMemcachedImage = DEFAULT_MEMCACHED_IMAGE;
        private boolean shellLessBackend = DEFAULT_SHELL_LESS_BACKEND;
        private String shellLessBackendDbfilename = DEFAULT_SHELL_LESS_BACKEND_DBFILENAME;
        private String dockerNetwork;
        private String clusterAnnounceHostname;

        private Builder() {
            // Allow instantiation only via ElastiCacheConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link ElastiCacheConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(ElastiCacheConfig instance) {
            super(instance);
            this.proxyBasePort = instance.getProxyBasePort();
            this.proxyPortsCount = instance.getProxyPortsCount();
            this.defaultImage = instance.getDefaultImage();
            this.defaultMemcachedImage = instance.getDefaultMemcachedImage();
            this.shellLessBackend = instance.isShellLessBackend();
            this.shellLessBackendDbfilename = instance.getShellLessBackendDbfilename();
            this.dockerNetwork = instance.getDockerNetwork();
            this.clusterAnnounceHostname = instance.getClusterAnnounceHostname().orElse(null);
        }

        /**
         * Sets the port range for the ElastiCache proxy.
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
         * Sets the default Docker image for ElastiCache (Valkey) instances.
         *
         * @param defaultImage the image name (default {@value DEFAULT_IMAGE})
         * @return this builder
         */
        public Builder defaultImage(String defaultImage) {
            this.defaultImage = defaultImage;
            return this;
        }

        /**
         * Sets the default Docker image for Memcached instances.
         *
         * @param defaultMemcachedImage the Memcached image name (default {@value DEFAULT_MEMCACHED_IMAGE})
         * @return this builder
         */
        public Builder defaultMemcachedImage(String defaultMemcachedImage) {
            this.defaultMemcachedImage = defaultMemcachedImage;
            return this;
        }

        /**
         * Sets whether the backend of a Redis or Valkey replication group is started and snapshotted the way an image
         * with no shell and no CLI needs: server flags go to the container as arguments instead of the
         * {@code VALKEY_EXTRA_FLAGS} hook, and a snapshot is taken with {@code SAVE} over the RESP connection and read
         * out of the container through the Docker archive API. Never inferred from the image name.
         *
         * @param shellLessBackend {@code true} to use the shell-less backend path (default {@value DEFAULT_SHELL_LESS_BACKEND})
         * @return this builder
         */
        public Builder shellLessBackend(boolean shellLessBackend) {
            this.shellLessBackend = shellLessBackend;
            return this;
        }

        /**
         * Sets the name of the snapshot file the server loads from its data directory at startup. A restore places
         * the snapshot under this name, and with {@link #shellLessBackend(boolean)} a snapshot export falls back to it
         * when the server does not report {@code dbfilename}. Set it to the name the image's server uses.
         *
         * @param shellLessBackendDbfilename the snapshot file name (default {@value DEFAULT_SHELL_LESS_BACKEND_DBFILENAME})
         * @return this builder
         */
        public Builder shellLessBackendDbfilename(String shellLessBackendDbfilename) {
            this.shellLessBackendDbfilename = shellLessBackendDbfilename;
            return this;
        }

        /**
         * Sets the Docker network that ElastiCache containers should join.
         *
         * @param dockerNetwork the network name, or {@code null} to use the default bridge
         * @return this builder
         */
        public Builder dockerNetwork(String dockerNetwork) {
            this.dockerNetwork = dockerNetwork;
            return this;
        }

        /**
         * Sets the hostname that cluster-mode nodes announce in {@code MOVED}/{@code ASK} redirects
         * and cluster topology, and that is reported as the {@code ConfigurationEndpoint}.
         *
         * <p>Must resolve to Floci from every client location; set it when the main hostname only
         * resolves inside Floci's Docker network.
         *
         * @param clusterAnnounceHostname the announce hostname, or {@code null} to use the main hostname
         * @return this builder
         */
        public Builder clusterAnnounceHostname(String clusterAnnounceHostname) {
            this.clusterAnnounceHostname = clusterAnnounceHostname;
            return this;
        }

        /**
         * Creates an immutable {@link ElastiCacheConfig} from this builder.
         *
         * @return the ElastiCache configuration
         */
        @Override
        public ElastiCacheConfig build() {
            return new ElastiCacheConfig(this);
        }
    }
}
