package io.floci.testcontainers.config.services;

import org.testcontainers.containers.Container;

/**
 * Configuration for FIS (Fault Injection Simulator)-specific container settings.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * FisConfig config = FisConfig.builder()
 *     .injectApiAnyService(true)
 *     .build();
 * }</pre>
 */
public class FisConfig extends AbstractServiceConfig<FisConfig.Builder> {

    private static final boolean DEFAULT_INJECT_API_ANY_SERVICE = false;

    private final boolean injectApiAnyService;

    private FisConfig(Builder builder) {
        super(builder);
        this.injectApiAnyService = builder.injectApiAnyService;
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
     * Returns whether the {@code aws:fis:inject-api-*} actions take any service namespace instead of only the
     * {@code ec2} and {@code kinesis} ones AWS supports.
     *
     * @return {@code true} if the inject-api actions take any service namespace
     */
    public boolean isInjectApiAnyService() {
        return injectApiAnyService;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_SERVICES_FIS_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_SERVICES_FIS_INJECT_API_ANY_SERVICE", String.valueOf(injectApiAnyService));
        }
    }

    /**
     * Builder for {@link FisConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, FisConfig> {

        private boolean injectApiAnyService = DEFAULT_INJECT_API_ANY_SERVICE;

        private Builder() {
            // Allow instantiation only via FisConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link FisConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(FisConfig instance) {
            super(instance);
            this.injectApiAnyService = instance.isInjectApiAnyService();
        }

        /**
         * Sets whether the {@code aws:fis:inject-api-*} actions take any service namespace instead of only the
         * {@code ec2} and {@code kinesis} ones AWS supports, so they can inject errors into the other services Floci
         * emulates.
         *
         * @param injectApiAnyService {@code true} to let the inject-api actions take any service namespace (default {@value DEFAULT_INJECT_API_ANY_SERVICE})
         * @return this builder
         */
        public Builder injectApiAnyService(boolean injectApiAnyService) {
            this.injectApiAnyService = injectApiAnyService;
            return this;
        }

        /**
         * Creates an immutable {@link FisConfig} from this builder.
         *
         * @return the FIS (Fault Injection Simulator) configuration
         */
        @Override
        public FisConfig build() {
            return new FisConfig(this);
        }
    }
}
