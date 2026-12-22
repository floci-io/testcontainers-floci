package io.floci.testcontainers.oci.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for OCI Events of Floci OCI.
 *
 * <p>Stores rules whose conditions match CloudEvents; Object Storage emits object events that matching rules deliver to
 * their actions (e.g. Notifications topics, Streaming streams or Functions).
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * EventsConfig config = EventsConfig.builder()
 *     .enabled(false)
 *     .build();
 * }</pre>
 */
public class EventsConfig extends AbstractServiceConfig<EventsConfig.Builder> {

    private EventsConfig(Builder builder) {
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
        container.withEnv("FLOCI_OCI_SERVICES_EVENTS_ENABLED", String.valueOf(isEnabled()));
    }

    /**
     * Builder for {@link EventsConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, EventsConfig> {

        private Builder() {
            // Allow instantiation only via EventsConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link EventsConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(EventsConfig instance) {
            super(instance);
        }

        /**
         * Creates an immutable {@link EventsConfig} from this builder.
         *
         * @return the OCI Events configuration
         */
        @Override
        public EventsConfig build() {
            return new EventsConfig(this);
        }
    }
}
