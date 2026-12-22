package io.floci.testcontainers.oci.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for OCI Container Instances of Floci OCI.
 *
 * <p>Each container instance runs its containers as sibling Docker containers that share the network namespace of a
 * pause container. In {@code mock} mode no container is started: container instances are management-plane only and
 * become {@code ACTIVE} at once.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * ContainerInstancesConfig config = ContainerInstancesConfig.builder()
 *     .mock(true)
 *     .pauseImage("registry.k8s.io/pause:3.9")
 *     .build();
 * }</pre>
 */
public class ContainerInstancesConfig extends AbstractServiceConfig<ContainerInstancesConfig.Builder> {

    private static final boolean DEFAULT_MOCK = false;
    private static final String DEFAULT_PAUSE_IMAGE = "registry.k8s.io/pause:3.10";

    private final boolean mock;
    private final String pauseImage;

    private ContainerInstancesConfig(Builder builder) {
        super(builder);
        this.mock = builder.mock;
        this.pauseImage = builder.pauseImage;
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
     * Returns whether no Docker container is started: container instances are management-plane only and become {@code
     * ACTIVE} at once.
     *
     * @return {@code true} if the service is mocked
     */
    public boolean isMock() {
        return mock;
    }

    /**
     * Returns the image of the container that holds each container instance's network namespace.
     *
     * @return the Docker image
     */
    public String getPauseImage() {
        return pauseImage;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_OCI_SERVICES_CONTAINERINSTANCES_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_OCI_SERVICES_CONTAINERINSTANCES_MOCK", String.valueOf(mock));
            container.withEnv("FLOCI_OCI_SERVICES_CONTAINERINSTANCES_PAUSE_IMAGE", pauseImage);
        }
    }

    @Override
    public boolean requiresDockerSocket() {
        return isEnabled() && !mock;
    }

    /**
     * Builder for {@link ContainerInstancesConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, ContainerInstancesConfig> {

        private boolean mock = DEFAULT_MOCK;
        private String pauseImage = DEFAULT_PAUSE_IMAGE;

        private Builder() {
            // Allow instantiation only via ContainerInstancesConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link ContainerInstancesConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(ContainerInstancesConfig instance) {
            super(instance);
            this.mock = instance.mock;
            this.pauseImage = instance.pauseImage;
        }

        /**
         * Sets whether no Docker container is started: container instances are management-plane only and become {@code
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
         * Sets the image of the container that holds each container instance's network namespace.
         *
         * @param pauseImage the Docker image (default {@value DEFAULT_PAUSE_IMAGE})
         * @return this builder
         */
        public Builder pauseImage(String pauseImage) {
            this.pauseImage = pauseImage;
            return this;
        }

        /**
         * Creates an immutable {@link ContainerInstancesConfig} from this builder.
         *
         * @return the OCI Container Instances configuration
         */
        @Override
        public ContainerInstancesConfig build() {
            return new ContainerInstancesConfig(this);
        }
    }
}
