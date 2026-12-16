package io.floci.testcontainers.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class IamConfigTest {

    @Test
    void shouldApplyDefaultIamConfig() {
        IamConfig config = IamConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.isEnforcementEnabled()).isFalse();
        assertThat(config.isSeedDeployerPrincipal()).isFalse();
        assertThat(config.getSeedDeployerAccessKeyId()).isEqualTo("floci");
        assertThat(config.getAccountAlias()).isEmpty();
        assertThat(config.getPartnerPermissionBoundariesPath()).isEmpty();
    }

    @Test
    void shouldApplyCustomIamConfig() {
        IamConfig config = IamConfig.builder()
                .enabled(false)
                .enforcementEnabled(true)
                .seedDeployerPrincipal(true)
                .seedDeployerAccessKeyId("AKIAFLOCIDEPLOYER01")
                .accountAlias("my-account-alias")
                .partnerPermissionBoundariesPath("/opt/floci/partner-boundaries.json")
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.isEnforcementEnabled()).isTrue();
        assertThat(config.isSeedDeployerPrincipal()).isTrue();
        assertThat(config.getSeedDeployerAccessKeyId()).isEqualTo("AKIAFLOCIDEPLOYER01");
        assertThat(config.getAccountAlias()).contains("my-account-alias");
        assertThat(config.getPartnerPermissionBoundariesPath()).contains("/opt/floci/partner-boundaries.json");
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        IamConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_IAM_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_IAM_ENFORCEMENT_ENABLED", "false")
                .containsEntry("FLOCI_SERVICES_IAM_SEED_DEPLOYER_PRINCIPAL", "false")
                .containsEntry("FLOCI_SERVICES_IAM_SEED_DEPLOYER_ACCESS_KEY_ID", "floci")
                .doesNotContainKey("FLOCI_SERVICES_IAM_ACCOUNT_ALIAS")
                .doesNotContainKey("FLOCI_SERVICES_IAM_PARTNER_PERMISSION_BOUNDARIES_PATH");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        IamConfig.builder()
                .enforcementEnabled(true)
                .seedDeployerPrincipal(true)
                .seedDeployerAccessKeyId("AKIAFLOCIDEPLOYER01")
                .accountAlias("my-account-alias")
                .partnerPermissionBoundariesPath("/opt/floci/partner-boundaries.json")
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_IAM_ENFORCEMENT_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_IAM_SEED_DEPLOYER_PRINCIPAL", "true")
                .containsEntry("FLOCI_SERVICES_IAM_SEED_DEPLOYER_ACCESS_KEY_ID", "AKIAFLOCIDEPLOYER01")
                .containsEntry("FLOCI_SERVICES_IAM_ACCOUNT_ALIAS", "my-account-alias")
                .containsEntry("FLOCI_SERVICES_IAM_PARTNER_PERMISSION_BOUNDARIES_PATH", "/opt/floci/partner-boundaries.json");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        IamConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_IAM_ENABLED", "false")
                .doesNotContainKey("FLOCI_SERVICES_IAM_ENFORCEMENT_ENABLED")
                .doesNotContainKey("FLOCI_SERVICES_IAM_SEED_DEPLOYER_PRINCIPAL")
                .doesNotContainKey("FLOCI_SERVICES_IAM_SEED_DEPLOYER_ACCESS_KEY_ID")
                .doesNotContainKey("FLOCI_SERVICES_IAM_ACCOUNT_ALIAS")
                .doesNotContainKey("FLOCI_SERVICES_IAM_PARTNER_PERMISSION_BOUNDARIES_PATH");
    }

    @Test
    void shouldNotApplyAccountAliasEnvVarWhenDisabled() {
        GenericContainer<?> container = genericContainer();
        IamConfig.builder().enabled(false).accountAlias("my-account-alias").build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap()).doesNotContainKey("FLOCI_SERVICES_IAM_ACCOUNT_ALIAS");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        IamConfig config = IamConfig.builder()
                .enabled(false)
                .enforcementEnabled(true)
                .seedDeployerPrincipal(true)
                .seedDeployerAccessKeyId("AKIAFLOCIDEPLOYER01")
                .accountAlias("my-account-alias")
                .partnerPermissionBoundariesPath("/opt/floci/partner-boundaries.json")
                .build();
        IamConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.isEnforcementEnabled()).isTrue();
        assertThat(copy.isSeedDeployerPrincipal()).isTrue();
        assertThat(copy.getSeedDeployerAccessKeyId()).isEqualTo("AKIAFLOCIDEPLOYER01");
        assertThat(copy.getAccountAlias()).contains("my-account-alias");
        assertThat(copy.getPartnerPermissionBoundariesPath()).contains("/opt/floci/partner-boundaries.json");
    }

}
