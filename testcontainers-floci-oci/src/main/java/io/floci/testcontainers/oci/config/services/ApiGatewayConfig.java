package io.floci.testcontainers.oci.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for OCI API Gateway of Floci OCI.
 *
 * <p>Gateways and deployments, plus a data plane that routes requests to the deployments' backends (HTTP backends,
 * stock responses, Functions).
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * ApiGatewayConfig config = ApiGatewayConfig.builder()
 *     .enabled(false)
 *     .build();
 * }</pre>
 */
public class ApiGatewayConfig extends AbstractServiceConfig<ApiGatewayConfig.Builder> {

    private ApiGatewayConfig(Builder builder) {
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
        container.withEnv("FLOCI_OCI_SERVICES_APIGATEWAY_ENABLED", String.valueOf(isEnabled()));
    }

    /**
     * Builder for {@link ApiGatewayConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, ApiGatewayConfig> {

        private Builder() {
            // Allow instantiation only via ApiGatewayConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link ApiGatewayConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(ApiGatewayConfig instance) {
            super(instance);
        }

        /**
         * Creates an immutable {@link ApiGatewayConfig} from this builder.
         *
         * @return the OCI API Gateway configuration
         */
        @Override
        public ApiGatewayConfig build() {
            return new ApiGatewayConfig(this);
        }
    }
}
