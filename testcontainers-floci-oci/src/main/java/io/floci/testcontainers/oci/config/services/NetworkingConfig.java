package io.floci.testcontainers.oci.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for OCI Networking (Core VCN) of Floci OCI.
 *
 * <p>VCNs, subnets and related resources of the Core networking API ({@code VirtualNetworkClient}). Other services
 * (OKE, Functions, Database with PostgreSQL, …) reject VCN and subnet OCIDs that do not exist, so keep this service
 * enabled while using them.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * NetworkingConfig config = NetworkingConfig.builder()
 *     .enabled(false)
 *     .build();
 * }</pre>
 */
public class NetworkingConfig extends AbstractServiceConfig<NetworkingConfig.Builder> {

    private NetworkingConfig(Builder builder) {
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
        container.withEnv("FLOCI_OCI_SERVICES_NETWORKING_ENABLED", String.valueOf(isEnabled()));
    }

    /**
     * Builder for {@link NetworkingConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, NetworkingConfig> {

        private Builder() {
            // Allow instantiation only via NetworkingConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link NetworkingConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(NetworkingConfig instance) {
            super(instance);
        }

        /**
         * Creates an immutable {@link NetworkingConfig} from this builder.
         *
         * @return the OCI Networking (Core VCN) configuration
         */
        @Override
        public NetworkingConfig build() {
            return new NetworkingConfig(this);
        }
    }
}
