package io.floci.testcontainers.config.services;

import org.testcontainers.containers.Container;

/**
 * Configuration for ECR-specific container settings.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * EcrConfig config = EcrConfig.builder()
 *     .enabled(true)
 *     .registryPortRange(5000, 100)
 *     .registryImage("registry:2")
 *     .build();
 * }</pre>
 */
public class EcrConfig extends AbstractServiceConfig<EcrConfig.Builder> {

    private static final String DEFAULT_REGISTRY_IMAGE = "registry:2";
    private static final String DEFAULT_REGISTRY_CONTAINER_NAME = "floci-ecr-registry";
    private static final int DEFAULT_REGISTRY_BASE_PORT = 5100;
    private static final int DEFAULT_REGISTRY_PORTS_COUNT = 10;
    private static final boolean DEFAULT_TLS_ENABLED = false;
    private static final String DEFAULT_URI_STYLE = "hostname";
    private static final boolean DEFAULT_TLS_URI = false;
    private static final boolean DEFAULT_PREFER_LOCAL_IMAGES = true;
    private static final boolean DEFAULT_LIFECYCLE_SWEEP_ENABLED = true;
    private static final long DEFAULT_LIFECYCLE_SWEEP_INTERVAL_SECONDS = 60L;

    private final String registryImage;
    private final String registryContainerName;
    private final int registryBasePort;
    private final int registryPortsCount;
    private final boolean tlsEnabled;
    private final String uriStyle;
    private final String dockerNetwork;
    private final boolean tlsUri;
    private final boolean preferLocalImages;
    private final boolean lifecycleSweepEnabled;
    private final long lifecycleSweepIntervalSeconds;

    private EcrConfig(Builder builder) {
        super(builder);
        this.registryImage = builder.registryImage;
        this.registryContainerName = builder.registryContainerName;
        this.registryBasePort = builder.registryBasePort;
        this.registryPortsCount = builder.registryPortsCount;
        this.tlsEnabled = builder.tlsEnabled;
        this.uriStyle = builder.uriStyle;
        this.dockerNetwork = builder.dockerNetwork;
        this.tlsUri = builder.tlsUri;
        this.preferLocalImages = builder.preferLocalImages;
        this.lifecycleSweepEnabled = builder.lifecycleSweepEnabled;
        this.lifecycleSweepIntervalSeconds = builder.lifecycleSweepIntervalSeconds;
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
     * Returns the Docker image used for the ECR registry.
     *
     * @return the registry image name
     */
    public String getRegistryImage() {
        return registryImage;
    }

    /**
     * Returns the container name for the ECR registry.
     *
     * @return the registry container name
     */
    public String getRegistryContainerName() {
        return registryContainerName;
    }

    /**
     * Returns the base port for the ECR registry port range.
     *
     * @return the base port
     */
    public int getRegistryBasePort() {
        return registryBasePort;
    }

    /**
     * Returns the number of ports allocated for the ECR registry, starting from {@link #getRegistryBasePort()}.
     *
     * @return the number of registry ports
     */
    public int getRegistryPortsCount() {
        return registryPortsCount;
    }

    /**
     * Returns the maximum port for the ECR registry port range.
     *
     * @return the maximum port
     */
    public int getRegistryMaxPort() {
        return registryBasePort + registryPortsCount - 1;
    }

    /**
     * Returns whether TLS is enabled for the ECR registry.
     *
     * @return {@code true} if TLS is enabled
     */
    public boolean isTlsEnabled() {
        return tlsEnabled;
    }

    /**
     * Returns the URI style for repositoryUri responses.
     *
     * @return {@code "hostname"} or {@code "path"}
     */
    public String getUriStyle() {
        return uriStyle;
    }

    /**
     * Returns the Docker network used for ECR registry containers, or {@code null} if not set.
     *
     * @return the Docker network name, or {@code null}
     */
    public String getDockerNetwork() {
        return dockerNetwork;
    }

    /**
     * Returns whether TLS registry hostnames are advertised in repository URIs when Floci's global TLS
     * listener is enabled.
     *
     * @return whether TLS registry hostnames are advertised in repository URIs when Floci's global TLS listener is enabled
     */
    public boolean isTlsUri() {
        return tlsUri;
    }

    /**
     * Returns whether an AWS-shaped ECR image URI that names an image already present on the Docker daemon is
     * used as-is.
     *
     * <p>When disabled, such a URI is always rewritten to Floci's loopback registry.
     *
     * @return whether an AWS-shaped ECR image URI that names an image already present on the Docker daemon is used as-is
     */
    public boolean isPreferLocalImages() {
        return preferLocalImages;
    }

    /**
     * Returns whether the background sweep that applies repository lifecycle policies runs.
     *
     * @return {@code true} if the lifecycle sweep is enabled
     */
    public boolean isLifecycleSweepEnabled() {
        return lifecycleSweepEnabled;
    }

    /**
     * Returns how often the lifecycle sweep runs, in seconds.
     *
     * @return the lifecycle sweep interval in seconds
     */
    public long getLifecycleSweepIntervalSeconds() {
        return lifecycleSweepIntervalSeconds;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_SERVICES_ECR_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_SERVICES_ECR_REGISTRY_IMAGE", registryImage);
            container.withEnv("FLOCI_SERVICES_ECR_REGISTRY_CONTAINER_NAME", registryContainerName);
            container.withEnv("FLOCI_SERVICES_ECR_REGISTRY_BASE_PORT", String.valueOf(registryBasePort));
            container.withEnv("FLOCI_SERVICES_ECR_REGISTRY_MAX_PORT", String.valueOf(getRegistryMaxPort()));
            container.withEnv("FLOCI_SERVICES_ECR_TLS_ENABLED", String.valueOf(tlsEnabled));
            container.withEnv("FLOCI_SERVICES_ECR_URI_STYLE", uriStyle);
            container.withEnv("FLOCI_SERVICES_ECR_KEEP_RUNNING_ON_SHUTDOWN", "false");

            if (dockerNetwork != null) {
                container.withEnv("FLOCI_SERVICES_ECR_DOCKER_NETWORK", dockerNetwork);
            }

            container.withEnv("FLOCI_SERVICES_ECR_TLS_URI", String.valueOf(tlsUri));
            container.withEnv("FLOCI_SERVICES_ECR_PREFER_LOCAL_IMAGES", String.valueOf(preferLocalImages));
            container.withEnv("FLOCI_SERVICES_ECR_LIFECYCLE_SWEEP_ENABLED", String.valueOf(lifecycleSweepEnabled));
            container.withEnv("FLOCI_SERVICES_ECR_LIFECYCLE_SWEEP_INTERVAL_SECONDS", String.valueOf(lifecycleSweepIntervalSeconds));
        }
    }

    @Override
    public void applyExposedPortsToContainer(Container<?> container) {
        if (isEnabled()) {
            for (int port = registryBasePort; port <= getRegistryMaxPort(); port++) {
                container.addExposedPorts(port);
            }
        }
    }

    @Override
    public boolean requiresDockerSocket() {
        return isEnabled();
    }

    /**
     * Builder for {@link EcrConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, EcrConfig> {

        private String registryImage = DEFAULT_REGISTRY_IMAGE;
        private String registryContainerName = DEFAULT_REGISTRY_CONTAINER_NAME;
        private int registryBasePort = DEFAULT_REGISTRY_BASE_PORT;
        private int registryPortsCount = DEFAULT_REGISTRY_PORTS_COUNT;
        private boolean tlsEnabled = DEFAULT_TLS_ENABLED;
        private String uriStyle = DEFAULT_URI_STYLE;
        private String dockerNetwork;
        private boolean tlsUri = DEFAULT_TLS_URI;
        private boolean preferLocalImages = DEFAULT_PREFER_LOCAL_IMAGES;
        private boolean lifecycleSweepEnabled = DEFAULT_LIFECYCLE_SWEEP_ENABLED;
        private long lifecycleSweepIntervalSeconds = DEFAULT_LIFECYCLE_SWEEP_INTERVAL_SECONDS;

        private Builder() {
            // Allow instantiation only via EcrConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link EcrConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(EcrConfig instance) {
            super(instance);
            this.registryImage = instance.getRegistryImage();
            this.registryContainerName = instance.getRegistryContainerName();
            this.registryBasePort = instance.getRegistryBasePort();
            this.registryPortsCount = instance.getRegistryPortsCount();
            this.tlsEnabled = instance.isTlsEnabled();
            this.uriStyle = instance.getUriStyle();
            this.dockerNetwork = instance.getDockerNetwork();
            this.tlsUri = instance.isTlsUri();
            this.preferLocalImages = instance.isPreferLocalImages();
            this.lifecycleSweepEnabled = instance.isLifecycleSweepEnabled();
            this.lifecycleSweepIntervalSeconds = instance.getLifecycleSweepIntervalSeconds();
        }

        /**
         * Sets the Docker image for the ECR registry.
         *
         * @param registryImage the image name (default {@value DEFAULT_REGISTRY_IMAGE})
         * @return this builder
         */
        public Builder registryImage(String registryImage) {
            this.registryImage = registryImage;
            return this;
        }

        /**
         * Sets the container name for the ECR registry.
         *
         * @param registryContainerName the container name (default {@value DEFAULT_REGISTRY_CONTAINER_NAME})
         * @return this builder
         */
        public Builder registryContainerName(String registryContainerName) {
            this.registryContainerName = registryContainerName;
            return this;
        }

        /**
         * Sets the port range for the ECR registry.
         *
         * @param basePort the base port (default {@value DEFAULT_REGISTRY_BASE_PORT})
         * @param amount   the amount of ports (default {@value DEFAULT_REGISTRY_PORTS_COUNT})
         * @return this builder
         */
        public Builder registryPortRange(int basePort, int amount) {
            this.registryBasePort = basePort;
            this.registryPortsCount = amount;
            return this;
        }

        /**
         * Sets whether TLS is enabled for the ECR registry.
         *
         * @param tlsEnabled {@code true} to enable TLS (default {@value DEFAULT_TLS_ENABLED})
         * @return this builder
         */
        public Builder tlsEnabled(boolean tlsEnabled) {
            this.tlsEnabled = tlsEnabled;
            return this;
        }

        /**
         * Sets the URI style for repositoryUri responses.
         *
         * @param uriStyle {@code "hostname"} or {@code "path"} (default {@value DEFAULT_URI_STYLE})
         * @return this builder
         */
        public Builder uriStyle(String uriStyle) {
            this.uriStyle = uriStyle;
            return this;
        }

        /**
         * Sets the Docker network that ECR registry containers should join.
         *
         * @param dockerNetwork the network name, or {@code null} to use the default bridge
         * @return this builder
         */
        public Builder dockerNetwork(String dockerNetwork) {
            this.dockerNetwork = dockerNetwork;
            return this;
        }

        /**
         * Sets whether TLS registry hostnames are advertised in repository URIs when Floci's global TLS
         * listener is enabled.
         *
         * @param tlsUri whether TLS registry hostnames are advertised in repository URIs when Floci's global TLS listener is enabled (default {@value DEFAULT_TLS_URI})
         * @return this builder
         */
        public Builder tlsUri(boolean tlsUri) {
            this.tlsUri = tlsUri;
            return this;
        }

        /**
         * Sets whether an AWS-shaped ECR image URI that names an image already present on the Docker daemon
         * is used as-is.
         *
         * <p>When disabled, such a URI is always rewritten to Floci's loopback registry.
         *
         * @param preferLocalImages whether an AWS-shaped ECR image URI that names an image already present on the Docker daemon is used as-is (default {@value DEFAULT_PREFER_LOCAL_IMAGES})
         * @return this builder
         */
        public Builder preferLocalImages(boolean preferLocalImages) {
            this.preferLocalImages = preferLocalImages;
            return this;
        }

        /**
         * Sets whether the background sweep that applies repository lifecycle policies runs, expiring the images
         * their rules select. When off, policies are checked and stored but nothing expires.
         *
         * @param lifecycleSweepEnabled {@code true} to run the lifecycle sweep (default {@value DEFAULT_LIFECYCLE_SWEEP_ENABLED})
         * @return this builder
         */
        public Builder lifecycleSweepEnabled(boolean lifecycleSweepEnabled) {
            this.lifecycleSweepEnabled = lifecycleSweepEnabled;
            return this;
        }

        /**
         * Sets how often the lifecycle sweep runs, in seconds. ECR expires an image within 24 hours of it meeting a
         * rule, so the interval only bounds how late Floci is.
         *
         * @param lifecycleSweepIntervalSeconds the lifecycle sweep interval in seconds (default {@value DEFAULT_LIFECYCLE_SWEEP_INTERVAL_SECONDS})
         * @return this builder
         */
        public Builder lifecycleSweepIntervalSeconds(long lifecycleSweepIntervalSeconds) {
            this.lifecycleSweepIntervalSeconds = lifecycleSweepIntervalSeconds;
            return this;
        }

        /**
         * Creates an immutable {@link EcrConfig} from this builder.
         *
         * @return the ECR configuration
         */
        @Override
        public EcrConfig build() {
            return new EcrConfig(this);
        }
    }
}
