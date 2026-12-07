package io.floci.testcontainers.az.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for Azure IoT Hub of Floci Azure.
 *
 * <p>IoT hubs ({@code Microsoft.Devices/IotHubs}) on ARM: the hub lifecycle and its shared access
 * policies and keys, plus the device identity registry of each hub.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * IotHubConfig config = IotHubConfig.builder()
 *     .enabled(false)
 *     .build();
 * }</pre>
 */
public class IotHubConfig extends AbstractServiceConfig<IotHubConfig.Builder> {

    private IotHubConfig(Builder builder) {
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
        container.withEnv("FLOCI_AZ_SERVICES_IOTHUB_ENABLED", String.valueOf(isEnabled()));
    }

    /**
     * Builder for {@link IotHubConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, IotHubConfig> {

        private Builder() {
            // Allow instantiation only via IotHubConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link IotHubConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(IotHubConfig instance) {
            super(instance);
        }

        /**
         * Creates an immutable {@link IotHubConfig} from this builder.
         *
         * @return the IoT Hub configuration
         */
        @Override
        public IotHubConfig build() {
            return new IotHubConfig(this);
        }
    }
}
