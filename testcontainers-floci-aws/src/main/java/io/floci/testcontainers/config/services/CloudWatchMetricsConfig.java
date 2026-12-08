package io.floci.testcontainers.config.services;

import org.testcontainers.containers.Container;

/**
 * Configuration for CloudWatch Metrics-specific container settings.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * CloudWatchMetricsConfig config = CloudWatchMetricsConfig.builder()
 *     .maxStoredDatapoints(5000)
 *     .build();
 * }</pre>
 */
public class CloudWatchMetricsConfig extends AbstractServiceConfig<CloudWatchMetricsConfig.Builder> {

    private static final int DEFAULT_MAX_STORED_DATAPOINTS = 100000;

    private final int maxStoredDatapoints;

    private CloudWatchMetricsConfig(Builder builder) {
        super(builder);
        this.maxStoredDatapoints = builder.maxStoredDatapoints;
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
     * Returns the upper bound on the datapoints kept per account in each namespace a service publishes by itself,
     * such as {@code AWS/SQS}.
     *
     * @return the maximum number of datapoints kept per account and service namespace, {@code 0} or less for no bound
     */
    public int getMaxStoredDatapoints() {
        return maxStoredDatapoints;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_SERVICES_CLOUDWATCHMETRICS_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_SERVICES_CLOUDWATCHMETRICS_MAX_STORED_DATAPOINTS", String.valueOf(maxStoredDatapoints));
        }
    }

    /**
     * Builder for {@link CloudWatchMetricsConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, CloudWatchMetricsConfig> {

        private int maxStoredDatapoints = DEFAULT_MAX_STORED_DATAPOINTS;

        private Builder() {
            // Allow instantiation only via CloudWatchMetricsConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link CloudWatchMetricsConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(CloudWatchMetricsConfig instance) {
            super(instance);
            this.maxStoredDatapoints = instance.getMaxStoredDatapoints();
        }

        /**
         * Sets the upper bound on the datapoints kept per account in each namespace a service publishes by itself,
         * such as {@code AWS/SQS}. Those services add datapoints for each resource every minute into a store held in
         * memory, so without a bound it outgrows the heap. Oldest datapoints are dropped first once exceeded;
         * {@code 0} or less keeps them all. Namespaces only a client's PutMetricData writes to are never cut back.
         *
         * @param maxStoredDatapoints the maximum number of datapoints kept per account and service namespace (default {@value DEFAULT_MAX_STORED_DATAPOINTS})
         * @return this builder
         */
        public Builder maxStoredDatapoints(int maxStoredDatapoints) {
            this.maxStoredDatapoints = maxStoredDatapoints;
            return this;
        }

        /**
         * Creates an immutable {@link CloudWatchMetricsConfig} from this builder.
         *
         * @return the CloudWatch Metrics configuration
         */
        @Override
        public CloudWatchMetricsConfig build() {
            return new CloudWatchMetricsConfig(this);
        }
    }
}
