package io.floci.testcontainers.oci.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for OCI Monitoring of Floci OCI.
 *
 * <p>Stores posted metric data points, answers MQL queries ({@code SummarizeMetricsData}) and evaluates alarms
 * periodically.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * MonitoringConfig config = MonitoringConfig.builder()
 *     .alarmEvaluationIntervalSeconds(5)
 *     .build();
 * }</pre>
 */
public class MonitoringConfig extends AbstractServiceConfig<MonitoringConfig.Builder> {

    private static final int DEFAULT_ALARM_EVALUATION_INTERVAL_SECONDS = 60;

    private final int alarmEvaluationIntervalSeconds;

    private MonitoringConfig(Builder builder) {
        super(builder);
        this.alarmEvaluationIntervalSeconds = builder.alarmEvaluationIntervalSeconds;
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
     * Returns how often alarms are evaluated; OCI evaluates them once per minute.
     *
     * @return the interval in seconds
     */
    public int getAlarmEvaluationIntervalSeconds() {
        return alarmEvaluationIntervalSeconds;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_OCI_SERVICES_MONITORING_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_OCI_SERVICES_MONITORING_ALARM_EVALUATION_INTERVAL_SECONDS",
                    String.valueOf(alarmEvaluationIntervalSeconds));
        }
    }

    /**
     * Builder for {@link MonitoringConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, MonitoringConfig> {

        private int alarmEvaluationIntervalSeconds = DEFAULT_ALARM_EVALUATION_INTERVAL_SECONDS;

        private Builder() {
            // Allow instantiation only via MonitoringConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link MonitoringConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(MonitoringConfig instance) {
            super(instance);
            this.alarmEvaluationIntervalSeconds = instance.alarmEvaluationIntervalSeconds;
        }

        /**
         * Sets how often alarms are evaluated; OCI evaluates them once per minute. Lower it to see alarms fire quickly
         * in tests.
         *
         * @param alarmEvaluationIntervalSeconds the interval in seconds (default {@value DEFAULT_ALARM_EVALUATION_INTERVAL_SECONDS})
         * @return this builder
         */
        public Builder alarmEvaluationIntervalSeconds(int alarmEvaluationIntervalSeconds) {
            this.alarmEvaluationIntervalSeconds = alarmEvaluationIntervalSeconds;
            return this;
        }

        /**
         * Creates an immutable {@link MonitoringConfig} from this builder.
         *
         * @return the OCI Monitoring configuration
         */
        @Override
        public MonitoringConfig build() {
            return new MonitoringConfig(this);
        }
    }
}
