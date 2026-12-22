package io.floci.testcontainers.config.services;

import org.testcontainers.containers.Container;

import java.util.Optional;

/**
 * Configuration for IAM-specific container settings.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * IamConfig config = IamConfig.builder()
 *     .enforcementEnabled(true)
 *     .build();
 * }</pre>
 */
public class IamConfig extends AbstractServiceConfig<IamConfig.Builder> {

    private static final boolean DEFAULT_ENFORCEMENT_ENABLED = false;
    private static final boolean DEFAULT_SEED_DEPLOYER_PRINCIPAL = false;
    private static final String DEFAULT_SEED_DEPLOYER_ACCESS_KEY_ID = "floci";

    private final boolean enforcementEnabled;
    private final boolean seedDeployerPrincipal;
    private final String seedDeployerAccessKeyId;
    private final String accountAlias;
    private final String partnerPermissionBoundariesPath;

    private IamConfig(Builder builder) {
        super(builder);
        this.enforcementEnabled = builder.enforcementEnabled;
        this.seedDeployerPrincipal = builder.seedDeployerPrincipal;
        this.seedDeployerAccessKeyId = builder.seedDeployerAccessKeyId;
        this.accountAlias = builder.accountAlias;
        this.partnerPermissionBoundariesPath = builder.partnerPermissionBoundariesPath;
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
     * Returns whether IAM enforcement is enabled.
     *
     * @return {@code true} if IAM enforcement is enabled
     */
    public boolean isEnforcementEnabled() {
        return enforcementEnabled;
    }

    /**
     * Returns whether the deployer principal should be seeded.
     *
     * @return {@code true} if the deployer principal should be seeded
     */
    public boolean isSeedDeployerPrincipal() {
        return seedDeployerPrincipal;
    }

    /**
     * Returns the access key ID of the seeded deployer's key.
     *
     * @return the access key ID of the seeded deployer's key
     */
    public String getSeedDeployerAccessKeyId() {
        return seedDeployerAccessKeyId;
    }

    /**
     * Returns the alias to seed for the default account at startup, so callers that read the
     * account alias find one without creating it first.
     *
     * @return the account alias, or {@link Optional#empty()} if the account has no alias
     */
    public Optional<String> getAccountAlias() {
        return Optional.ofNullable(accountAlias);
    }

    /**
     * Returns the path, inside the container, of the file holding the permissions boundaries AWS registers for a
     * delegation partner out of band.
     *
     * @return the container path of the partner permissions boundaries file, or {@link Optional#empty()} if not configured
     */
    public Optional<String> getPartnerPermissionBoundariesPath() {
        return Optional.ofNullable(partnerPermissionBoundariesPath);
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_SERVICES_IAM_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_SERVICES_IAM_ENFORCEMENT_ENABLED", String.valueOf(enforcementEnabled));
            container.withEnv("FLOCI_SERVICES_IAM_SEED_DEPLOYER_PRINCIPAL", String.valueOf(seedDeployerPrincipal));
            container.withEnv("FLOCI_SERVICES_IAM_SEED_DEPLOYER_ACCESS_KEY_ID", seedDeployerAccessKeyId);

            if (accountAlias != null) {
                container.withEnv("FLOCI_SERVICES_IAM_ACCOUNT_ALIAS", accountAlias);
            }
            if (partnerPermissionBoundariesPath != null) {
                container.withEnv("FLOCI_SERVICES_IAM_PARTNER_PERMISSION_BOUNDARIES_PATH", partnerPermissionBoundariesPath);
            }
        }
    }

    /**
     * Builder for {@link IamConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, IamConfig> {

        private boolean enforcementEnabled = DEFAULT_ENFORCEMENT_ENABLED;
        private boolean seedDeployerPrincipal = DEFAULT_SEED_DEPLOYER_PRINCIPAL;
        private String seedDeployerAccessKeyId = DEFAULT_SEED_DEPLOYER_ACCESS_KEY_ID;
        private String accountAlias;
        private String partnerPermissionBoundariesPath;

        private Builder() {
            // Allow instantiation only via IamConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link IamConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(IamConfig instance) {
            super(instance);
            this.enforcementEnabled = instance.isEnforcementEnabled();
            this.seedDeployerPrincipal = instance.isSeedDeployerPrincipal();
            this.seedDeployerAccessKeyId = instance.getSeedDeployerAccessKeyId();
            this.accountAlias = instance.getAccountAlias().orElse(null);
            this.partnerPermissionBoundariesPath = instance.getPartnerPermissionBoundariesPath().orElse(null);
        }

        /**
         * Enables or disables IAM enforcement.
         *
         * @param enforcementEnabled {@code true} to enable enforcement (default {@value DEFAULT_ENFORCEMENT_ENABLED})
         * @return this builder
         */
        public Builder enforcementEnabled(boolean enforcementEnabled) {
            this.enforcementEnabled = enforcementEnabled;
            return this;
        }

        /**
         * Enables or disables seeding the deployer principal.
         *
         * @param seedDeployerPrincipal {@code true} to seed the deployer principal (default {@value DEFAULT_SEED_DEPLOYER_PRINCIPAL})
         * @return this builder
         */
        public Builder seedDeployerPrincipal(boolean seedDeployerPrincipal) {
            this.seedDeployerPrincipal = seedDeployerPrincipal;
            return this;
        }

        /**
         * Sets the access key ID of the seeded deployer's key. The default {@code floci} is shorter than the 16
         * characters IAM requires of an AccessKeyId, so DeleteAccessKey and UpdateAccessKey refuse it; an ID of 16 to
         * 128 word characters lets the key be retired like any other. Floci refuses to start with any other value
         * outside that format.
         *
         * @param seedDeployerAccessKeyId the access key ID of the seeded deployer's key (default {@value DEFAULT_SEED_DEPLOYER_ACCESS_KEY_ID})
         * @return this builder
         */
        public Builder seedDeployerAccessKeyId(String seedDeployerAccessKeyId) {
            this.seedDeployerAccessKeyId = seedDeployerAccessKeyId;
            return this;
        }

        /**
         * Sets the alias to seed for the default account at startup, so callers that read the
         * account alias find one without creating it first.
         *
         * @param accountAlias the account alias, or {@code null} for no alias (the AWS default)
         * @return this builder
         */
        public Builder accountAlias(String accountAlias) {
            this.accountAlias = accountAlias;
            return this;
        }

        /**
         * Sets the path, inside the container, of a file holding the permissions boundaries AWS registers for a
         * delegation partner out of band, as a JSON object of partner account id to an object of boundary ARN to policy
         * document. A delegation request a registered partner files carries what this names. When unset, nothing is
         * registered: a request reports no {@code RolePermissionRestrictionArns} and a role created with delegated
         * credentials carries only the boundary its own call asks for.
         *
         * <p>The file must exist in the container, e.g. copied in with
         * {@link org.testcontainers.containers.GenericContainer#withCopyToContainer withCopyToContainer}.
         *
         * @param partnerPermissionBoundariesPath the container path of the partner permissions boundaries file, or {@code null} to use Floci's default
         * @return this builder
         */
        public Builder partnerPermissionBoundariesPath(String partnerPermissionBoundariesPath) {
            this.partnerPermissionBoundariesPath = partnerPermissionBoundariesPath;
            return this;
        }

        /**
         * Creates an immutable {@link IamConfig} from this builder.
         *
         * @return the IAM configuration
         */
        @Override
        public IamConfig build() {
            return new IamConfig(this);
        }
    }
}
