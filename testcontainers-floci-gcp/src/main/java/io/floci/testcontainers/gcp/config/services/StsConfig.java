package io.floci.testcontainers.gcp.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for Security Token Service of Floci GCP.
 *
 * <p>The Security Token Service ({@code sts.googleapis.com}) exchanges external credentials (e.g. for
 * workload identity federation or downscoped tokens) for access tokens.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * StsConfig config = StsConfig.builder()
 *     .allowPrivateOidcDiscovery(true)
 *     .build();
 * }</pre>
 */
public class StsConfig extends AbstractServiceConfig<StsConfig.Builder> {

    private static final boolean DEFAULT_ALLOW_PRIVATE_OIDC_DISCOVERY = false;

    private final boolean allowPrivateOidcDiscovery;

    private StsConfig(Builder builder) {
        super(builder);
        this.allowPrivateOidcDiscovery = builder.allowPrivateOidcDiscovery;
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
     * Returns whether OIDC discovery during workload identity federation token exchange may use {@code http://}
     * and loopback or private-network hosts for the issuer's {@code /.well-known/openid-configuration} and
     * {@code jwks_uri}.
     *
     * @return {@code true} if local/private OIDC discovery is allowed
     */
    public boolean isAllowPrivateOidcDiscovery() {
        return allowPrivateOidcDiscovery;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_GCP_SERVICES_STS_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_GCP_SERVICES_STS_ALLOW_PRIVATE_OIDC_DISCOVERY",
                    String.valueOf(allowPrivateOidcDiscovery));
        }
    }

    /**
     * Builder for {@link StsConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, StsConfig> {

        private boolean allowPrivateOidcDiscovery = DEFAULT_ALLOW_PRIVATE_OIDC_DISCOVERY;

        private Builder() {
            // Allow instantiation only via StsConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link StsConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(StsConfig instance) {
            super(instance);
            this.allowPrivateOidcDiscovery = instance.allowPrivateOidcDiscovery;
        }

        /**
         * Sets whether OIDC discovery during workload identity federation token exchange may use {@code http://}
         * and loopback or private-network hosts for the issuer's {@code /.well-known/openid-configuration} and
         * {@code jwks_uri}. By default Floci GCP requires {@code https://} and rejects such hosts; enable this for
         * a local test identity provider. Link-local hosts, redirects and HTTPS-to-HTTP downgrades of the
         * {@code jwks_uri} stay blocked either way.
         *
         * @param allowPrivateOidcDiscovery whether to allow local/private OIDC discovery (default {@value DEFAULT_ALLOW_PRIVATE_OIDC_DISCOVERY})
         * @return this builder
         */
        public Builder allowPrivateOidcDiscovery(boolean allowPrivateOidcDiscovery) {
            this.allowPrivateOidcDiscovery = allowPrivateOidcDiscovery;
            return this;
        }

        /**
         * Creates an immutable {@link StsConfig} from this builder.
         *
         * @return the Security Token Service configuration
         */
        @Override
        public StsConfig build() {
            return new StsConfig(this);
        }
    }
}
