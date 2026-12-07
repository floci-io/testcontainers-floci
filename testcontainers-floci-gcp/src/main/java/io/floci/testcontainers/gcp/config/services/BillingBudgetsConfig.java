package io.floci.testcontainers.gcp.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for Cloud Billing Budgets of Floci GCP.
 *
 * <p>The Cloud Billing Budget API ({@code billingbudgets.googleapis.com}, v1) is served over REST JSON only (the
 * gRPC {@code BudgetService} is not served): budgets can be created, read, listed, updated and deleted under a
 * billing account. Spend is not tracked, so budgets never cross a threshold and no notification is published.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * BillingBudgetsConfig config = BillingBudgetsConfig.builder()
 *     .enabled(false)
 *     .build();
 * }</pre>
 */
public class BillingBudgetsConfig extends AbstractServiceConfig<BillingBudgetsConfig.Builder> {

    private BillingBudgetsConfig(Builder builder) {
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
        container.withEnv("FLOCI_GCP_SERVICES_BILLINGBUDGETS_ENABLED", String.valueOf(isEnabled()));
    }

    /**
     * Builder for {@link BillingBudgetsConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, BillingBudgetsConfig> {

        private Builder() {
            // Allow instantiation only via BillingBudgetsConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link BillingBudgetsConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(BillingBudgetsConfig instance) {
            super(instance);
        }

        /**
         * Creates an immutable {@link BillingBudgetsConfig} from this builder.
         *
         * @return the Cloud Billing Budgets configuration
         */
        @Override
        public BillingBudgetsConfig build() {
            return new BillingBudgetsConfig(this);
        }
    }
}
