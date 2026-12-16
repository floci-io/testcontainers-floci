package io.floci.testcontainers.oci.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for OCI DNS of Floci OCI.
 *
 * <p>Zones, records, views and resolvers of the OCI DNS API. This is the emulated DNS service, not the embedded DNS
 * server of Floci OCI itself ({@code FLOCI_OCI_DNS_*}).
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * DnsConfig config = DnsConfig.builder()
 *     .enabled(false)
 *     .build();
 * }</pre>
 */
public class DnsConfig extends AbstractServiceConfig<DnsConfig.Builder> {

    private DnsConfig(Builder builder) {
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
        container.withEnv("FLOCI_OCI_SERVICES_DNS_ENABLED", String.valueOf(isEnabled()));
    }

    /**
     * Builder for {@link DnsConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, DnsConfig> {

        private Builder() {
            // Allow instantiation only via DnsConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link DnsConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(DnsConfig instance) {
            super(instance);
        }

        /**
         * Creates an immutable {@link DnsConfig} from this builder.
         *
         * @return the OCI DNS configuration
         */
        @Override
        public DnsConfig build() {
            return new DnsConfig(this);
        }
    }
}
