package io.floci.testcontainers.oci.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for OCI NoSQL Database of Floci OCI.
 *
 * <p>Tables, rows and SQL queries; rows with a time to live are deleted by a periodic sweep.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * NosqlConfig config = NosqlConfig.builder()
 *     .ttlSweepIntervalSeconds(5)
 *     .build();
 * }</pre>
 */
public class NosqlConfig extends AbstractServiceConfig<NosqlConfig.Builder> {

    private static final int DEFAULT_TTL_SWEEP_INTERVAL_SECONDS = 60;

    private final int ttlSweepIntervalSeconds;

    private NosqlConfig(Builder builder) {
        super(builder);
        this.ttlSweepIntervalSeconds = builder.ttlSweepIntervalSeconds;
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
     * Returns how often rows whose time to live has passed are deleted.
     *
     * @return the interval in seconds
     */
    public int getTtlSweepIntervalSeconds() {
        return ttlSweepIntervalSeconds;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_OCI_SERVICES_NOSQL_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_OCI_SERVICES_NOSQL_TTL_SWEEP_INTERVAL_SECONDS",
                    String.valueOf(ttlSweepIntervalSeconds));
        }
    }

    /**
     * Builder for {@link NosqlConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, NosqlConfig> {

        private int ttlSweepIntervalSeconds = DEFAULT_TTL_SWEEP_INTERVAL_SECONDS;

        private Builder() {
            // Allow instantiation only via NosqlConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link NosqlConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(NosqlConfig instance) {
            super(instance);
            this.ttlSweepIntervalSeconds = instance.ttlSweepIntervalSeconds;
        }

        /**
         * Sets how often rows whose time to live has passed are deleted. Lower it to see expired rows disappear quickly
         * in tests.
         *
         * @param ttlSweepIntervalSeconds the interval in seconds (default {@value DEFAULT_TTL_SWEEP_INTERVAL_SECONDS})
         * @return this builder
         */
        public Builder ttlSweepIntervalSeconds(int ttlSweepIntervalSeconds) {
            this.ttlSweepIntervalSeconds = ttlSweepIntervalSeconds;
            return this;
        }

        /**
         * Creates an immutable {@link NosqlConfig} from this builder.
         *
         * @return the OCI NoSQL Database configuration
         */
        @Override
        public NosqlConfig build() {
            return new NosqlConfig(this);
        }
    }
}
