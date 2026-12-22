package io.floci.testcontainers.oci.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for OCI Notifications of Floci OCI.
 *
 * <p>Topics, subscriptions and message delivery: published messages are delivered to the confirmed subscriptions of a
 * topic (e.g. HTTPS endpoints).
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * NotificationsConfig config = NotificationsConfig.builder()
 *     .enabled(false)
 *     .build();
 * }</pre>
 */
public class NotificationsConfig extends AbstractServiceConfig<NotificationsConfig.Builder> {

    private NotificationsConfig(Builder builder) {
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
        container.withEnv("FLOCI_OCI_SERVICES_NOTIFICATIONS_ENABLED", String.valueOf(isEnabled()));
    }

    /**
     * Builder for {@link NotificationsConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, NotificationsConfig> {

        private Builder() {
            // Allow instantiation only via NotificationsConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link NotificationsConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(NotificationsConfig instance) {
            super(instance);
        }

        /**
         * Creates an immutable {@link NotificationsConfig} from this builder.
         *
         * @return the OCI Notifications configuration
         */
        @Override
        public NotificationsConfig build() {
            return new NotificationsConfig(this);
        }
    }
}
