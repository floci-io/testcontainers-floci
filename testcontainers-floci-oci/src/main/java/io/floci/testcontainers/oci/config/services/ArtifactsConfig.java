package io.floci.testcontainers.oci.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for OCI Container Registry (OCIR, Artifacts) of Floci OCI.
 *
 * <p>The management plane (container repositories and the container configuration) is served on the Floci OCI endpoint,
 * as is the Docker Registry V2 data plane ({@code /v2/}, answering only on a host with an {@code ocir} label). The data
 * plane is backed by one shared Docker Distribution registry container that Floci OCI starts as a sibling container on
 * the first data-plane request and publishes on the Docker host. In {@code mock} mode no registry container is started:
 * repositories and the container configuration work fully, image lists are empty and the {@code /v2/} data plane
 * answers {@code 503}.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * ArtifactsConfig config = ArtifactsConfig.builder()
 *     .mock(true)
 *     .registryImage("registry:2.8")
 *     .registryPortRange(25200, 5)
 *     .build();
 * }</pre>
 */
public class ArtifactsConfig extends AbstractServiceConfig<ArtifactsConfig.Builder> {

    private static final boolean DEFAULT_MOCK = false;
    private static final String DEFAULT_REGISTRY_IMAGE = "registry:2";
    private static final int DEFAULT_REGISTRY_BASE_PORT = 5200;
    private static final int DEFAULT_REGISTRY_PORTS_COUNT = 10;

    private final boolean mock;
    private final String registryImage;
    private final int registryBasePort;
    private final int registryPortsCount;

    private ArtifactsConfig(Builder builder) {
        super(builder);
        this.mock = builder.mock;
        this.registryImage = builder.registryImage;
        this.registryBasePort = builder.registryBasePort;
        this.registryPortsCount = builder.registryPortsCount;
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
     * Returns whether no Docker container is started: repositories and the container configuration work fully, image
     * lists are empty and the {@code /v2/} data plane answers {@code 503}.
     *
     * @return {@code true} if the service is mocked
     */
    public boolean isMock() {
        return mock;
    }

    /**
     * Returns the Docker Distribution image backing the OCIR data plane.
     *
     * @return the Docker image
     */
    public String getRegistryImage() {
        return registryImage;
    }

    /**
     * Returns the first port of the host port range the registry container is published on.
     *
     * @return the base port
     */
    public int getRegistryBasePort() {
        return registryBasePort;
    }

    /**
     * Returns the number of ports of the host port range the registry container is published on, starting from {@link
     * #getRegistryBasePort()}.
     *
     * @return the number of ports
     */
    public int getRegistryPortsCount() {
        return registryPortsCount;
    }

    /**
     * Returns the last port of the host port range the registry container is published on.
     *
     * @return the maximum port
     */
    public int getRegistryMaxPort() {
        return registryBasePort + registryPortsCount - 1;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_OCI_SERVICES_ARTIFACTS_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_OCI_SERVICES_ARTIFACTS_MOCK", String.valueOf(mock));
            container.withEnv("FLOCI_OCI_SERVICES_ARTIFACTS_REGISTRY_IMAGE", registryImage);
            container.withEnv("FLOCI_OCI_SERVICES_ARTIFACTS_REGISTRY_BASE_PORT", String.valueOf(registryBasePort));
            container.withEnv("FLOCI_OCI_SERVICES_ARTIFACTS_REGISTRY_MAX_PORT", String.valueOf(getRegistryMaxPort()));
        }
    }

    @Override
    public boolean requiresDockerSocket() {
        return isEnabled() && !mock;
    }

    /**
     * Builder for {@link ArtifactsConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, ArtifactsConfig> {

        private boolean mock = DEFAULT_MOCK;
        private String registryImage = DEFAULT_REGISTRY_IMAGE;
        private int registryBasePort = DEFAULT_REGISTRY_BASE_PORT;
        private int registryPortsCount = DEFAULT_REGISTRY_PORTS_COUNT;

        private Builder() {
            // Allow instantiation only via ArtifactsConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link ArtifactsConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(ArtifactsConfig instance) {
            super(instance);
            this.mock = instance.mock;
            this.registryImage = instance.registryImage;
            this.registryBasePort = instance.registryBasePort;
            this.registryPortsCount = instance.registryPortsCount;
        }

        /**
         * Sets whether no Docker container is started: repositories and the container configuration work fully, image
         * lists are empty and the {@code /v2/} data plane answers {@code 503}. Useful for tests without Docker.
         *
         * @param mock {@code true} to mock the service without Docker (default {@value DEFAULT_MOCK})
         * @return this builder
         */
        public Builder mock(boolean mock) {
            this.mock = mock;
            return this;
        }

        /**
         * Sets the Docker Distribution image backing the OCIR data plane.
         *
         * @param registryImage the Docker image (default {@value DEFAULT_REGISTRY_IMAGE})
         * @return this builder
         */
        public Builder registryImage(String registryImage) {
            this.registryImage = registryImage;
            return this;
        }

        /**
         * Sets the host port range the registry container is published on. Floci itself allows 5200-5299; this module
         * defaults to 10 ports.
         *
         * @param basePort the first port of the range (default {@value DEFAULT_REGISTRY_BASE_PORT})
         * @param amount   the number of ports in the range (default {@value DEFAULT_REGISTRY_PORTS_COUNT})
         * @return this builder
         */
        public Builder registryPortRange(int basePort, int amount) {
            this.registryBasePort = basePort;
            this.registryPortsCount = amount;
            return this;
        }

        /**
         * Creates an immutable {@link ArtifactsConfig} from this builder.
         *
         * @return the OCI Container Registry (OCIR, Artifacts) configuration
         */
        @Override
        public ArtifactsConfig build() {
            return new ArtifactsConfig(this);
        }
    }
}
