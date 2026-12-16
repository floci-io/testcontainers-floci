package io.floci.testcontainers.oci.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for OCI Load Balancer of Floci OCI.
 *
 * <p>Load balancers, backend sets, backends and listeners of the Load Balancer API. Only the management plane is
 * emulated: listeners bind no port, carry no traffic, and health reads {@code UNKNOWN}.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * LoadBalancerConfig config = LoadBalancerConfig.builder()
 *     .enabled(false)
 *     .build();
 * }</pre>
 */
public class LoadBalancerConfig extends AbstractServiceConfig<LoadBalancerConfig.Builder> {

    private LoadBalancerConfig(Builder builder) {
        super(builder);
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

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_OCI_SERVICES_LOADBALANCER_ENABLED", String.valueOf(isEnabled()));
    }

    /**
     * Builder for {@link LoadBalancerConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, LoadBalancerConfig> {

        private Builder() {
            // Allow instantiation only via LoadBalancerConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link LoadBalancerConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(LoadBalancerConfig instance) {
            super(instance);
        }

        /**
         * Creates an immutable {@link LoadBalancerConfig} from this builder.
         *
         * @return the OCI Load Balancer configuration
         */
        @Override
        public LoadBalancerConfig build() {
            return new LoadBalancerConfig(this);
        }
    }
}
