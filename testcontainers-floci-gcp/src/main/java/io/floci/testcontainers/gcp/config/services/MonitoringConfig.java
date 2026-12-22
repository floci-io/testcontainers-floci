package io.floci.testcontainers.gcp.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for Cloud Monitoring of Floci GCP.
 *
 * <p>Cloud Monitoring is served via gRPC and REST on the main port. Besides metrics and time series, Floci GCP
 * evaluates alert policies in the background (notifying webhook, Pub/Sub and logged notification channels) and
 * probes the targets of {@code uptime_url} uptime checks.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * MonitoringConfig config = MonitoringConfig.builder()
 *     .evaluationIntervalSeconds(5)
 *     .uptimeChecksEnabled(false)
 *     .build();
 * }</pre>
 */
public class MonitoringConfig extends AbstractServiceConfig<MonitoringConfig.Builder> {

    private static final boolean DEFAULT_ALERTING_ENABLED = true;
    private static final long DEFAULT_EVALUATION_INTERVAL_SECONDS = 30;
    private static final boolean DEFAULT_UPTIME_CHECKS_ENABLED = true;
    private static final long DEFAULT_UPTIME_TICK_INTERVAL_SECONDS = 10;

    private final boolean alertingEnabled;
    private final long evaluationIntervalSeconds;
    private final boolean uptimeChecksEnabled;
    private final long uptimeTickIntervalSeconds;

    private MonitoringConfig(Builder builder) {
        super(builder);
        this.alertingEnabled = builder.alertingEnabled;
        this.evaluationIntervalSeconds = builder.evaluationIntervalSeconds;
        this.uptimeChecksEnabled = builder.uptimeChecksEnabled;
        this.uptimeTickIntervalSeconds = builder.uptimeTickIntervalSeconds;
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
     * Returns whether alert policies are evaluated. When disabled, alert policies are stored but never evaluated,
     * so no alert or notification is produced.
     *
     * @return {@code true} if alert policies are evaluated
     */
    public boolean isAlertingEnabled() {
        return alertingEnabled;
    }

    /**
     * Returns the interval in seconds between alert policy evaluations.
     *
     * @return the alert policy evaluation interval in seconds
     */
    public long getEvaluationIntervalSeconds() {
        return evaluationIntervalSeconds;
    }

    /**
     * Returns whether uptime checks are run. When disabled, uptime checks are stored but never run, so no
     * {@code uptime_check} time series is written.
     *
     * @return {@code true} if uptime checks are run
     */
    public boolean isUptimeChecksEnabled() {
        return uptimeChecksEnabled;
    }

    /**
     * Returns how often, in seconds, the prober looks for uptime checks whose period has elapsed.
     *
     * @return the uptime prober tick interval in seconds
     */
    public long getUptimeTickIntervalSeconds() {
        return uptimeTickIntervalSeconds;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_GCP_SERVICES_MONITORING_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_GCP_SERVICES_MONITORING_ALERTING_ENABLED", String.valueOf(alertingEnabled));
            container.withEnv("FLOCI_GCP_SERVICES_MONITORING_EVALUATION_INTERVAL_SECONDS",
                    String.valueOf(evaluationIntervalSeconds));
            container.withEnv("FLOCI_GCP_SERVICES_MONITORING_UPTIME_CHECKS_ENABLED",
                    String.valueOf(uptimeChecksEnabled));
            container.withEnv("FLOCI_GCP_SERVICES_MONITORING_UPTIME_TICK_INTERVAL_SECONDS",
                    String.valueOf(uptimeTickIntervalSeconds));
        }
    }

    /**
     * Builder for {@link MonitoringConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, MonitoringConfig> {

        private boolean alertingEnabled = DEFAULT_ALERTING_ENABLED;
        private long evaluationIntervalSeconds = DEFAULT_EVALUATION_INTERVAL_SECONDS;
        private boolean uptimeChecksEnabled = DEFAULT_UPTIME_CHECKS_ENABLED;
        private long uptimeTickIntervalSeconds = DEFAULT_UPTIME_TICK_INTERVAL_SECONDS;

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
            this.alertingEnabled = instance.alertingEnabled;
            this.evaluationIntervalSeconds = instance.evaluationIntervalSeconds;
            this.uptimeChecksEnabled = instance.uptimeChecksEnabled;
            this.uptimeTickIntervalSeconds = instance.uptimeTickIntervalSeconds;
        }

        /**
         * Sets whether alert policies are evaluated. Floci GCP evaluates threshold and absence conditions in the
         * background, opens and closes alerts and notifies the policies' notification channels. When disabled,
         * alert policies are stored but never evaluated, so no alert or notification is produced.
         *
         * @param alertingEnabled whether to evaluate alert policies (default {@value DEFAULT_ALERTING_ENABLED})
         * @return this builder
         */
        public Builder alertingEnabled(boolean alertingEnabled) {
            this.alertingEnabled = alertingEnabled;
            return this;
        }

        /**
         * Sets the interval in seconds between alert policy evaluations.
         *
         * @param evaluationIntervalSeconds the evaluation interval in seconds (default {@value DEFAULT_EVALUATION_INTERVAL_SECONDS})
         * @return this builder
         */
        public Builder evaluationIntervalSeconds(long evaluationIntervalSeconds) {
            this.evaluationIntervalSeconds = evaluationIntervalSeconds;
            return this;
        }

        /**
         * Sets whether uptime checks are run. Floci GCP probes each {@code uptime_url} check over HTTP(S) or TCP
         * once per check period and writes the {@code monitoring.googleapis.com/uptime_check/*} time series. When
         * disabled, uptime checks are stored but never run, so no {@code uptime_check} time series is written.
         *
         * @param uptimeChecksEnabled whether to run uptime checks (default {@value DEFAULT_UPTIME_CHECKS_ENABLED})
         * @return this builder
         */
        public Builder uptimeChecksEnabled(boolean uptimeChecksEnabled) {
            this.uptimeChecksEnabled = uptimeChecksEnabled;
            return this;
        }

        /**
         * Sets how often, in seconds, the prober looks for uptime checks whose period has elapsed.
         *
         * @param uptimeTickIntervalSeconds the prober tick interval in seconds (default {@value DEFAULT_UPTIME_TICK_INTERVAL_SECONDS})
         * @return this builder
         */
        public Builder uptimeTickIntervalSeconds(long uptimeTickIntervalSeconds) {
            this.uptimeTickIntervalSeconds = uptimeTickIntervalSeconds;
            return this;
        }

        /**
         * Creates an immutable {@link MonitoringConfig} from this builder.
         *
         * @return the Cloud Monitoring configuration
         */
        @Override
        public MonitoringConfig build() {
            return new MonitoringConfig(this);
        }
    }
}
