package io.floci.testcontainers.az.config;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.core.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

class ParityConfigTest {

    @Test
    void shouldApplyDefaultParityConfig() {
        ParityConfig config = ParityConfig.builder().build();
        assertThat(config.getLevel()).isEqualTo(ParityConfig.Level.COMPAT);
        assertThat(config.getStrictTokens()).isEmpty();
        assertThat(config.getSubscriptionListing()).isEmpty();
        assertThat(config.getStrictSubscriptions()).isEmpty();
        assertThat(config.getResourceGroupSemantics()).isEmpty();
        assertThat(config.getResourceGroupDelete()).isEmpty();
        assertThat(config.getStrictResourceGroups()).isEmpty();
        assertThat(config.getStrictProviders()).isEmpty();
        assertThat(config.getStrictNames()).isEmpty();
        assertThat(config.getLocationNormalize()).isEmpty();
        assertThat(config.getStrictLocations()).isEmpty();
        assertThat(config.getTenantScoping()).isEmpty();
        assertThat(config.getStrictSearchKeys()).isEmpty();
        assertThat(config.getStrictStorageKeys()).isEmpty();
        assertThat(config.getStrictDiagnosticSettings()).isEmpty();
        assertThat(config.getStrictStorageAccess()).isEmpty();
    }

    @Test
    void shouldApplyCustomParityConfig() {
        ParityConfig config = customConfig();
        assertThat(config.getLevel()).isEqualTo(ParityConfig.Level.AZURE);
        assertThat(config.getStrictTokens()).contains(true);
        assertThat(config.getSubscriptionListing()).contains(false);
        assertThat(config.getStrictSubscriptions()).contains(true);
        assertThat(config.getResourceGroupSemantics()).contains(false);
        assertThat(config.getResourceGroupDelete()).contains(false);
        assertThat(config.getStrictResourceGroups()).contains(true);
        assertThat(config.getStrictProviders()).contains(true);
        assertThat(config.getStrictNames()).contains(true);
        assertThat(config.getLocationNormalize()).contains(false);
        assertThat(config.getStrictLocations()).contains(true);
        assertThat(config.getTenantScoping()).contains(false);
        assertThat(config.getStrictSearchKeys()).contains(true);
        assertThat(config.getStrictStorageKeys()).contains(false);
        assertThat(config.getStrictDiagnosticSettings()).contains(true);
        assertThat(config.getStrictStorageAccess()).contains(false);
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        ParityConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_AZ_PARITY", "compat")
                .doesNotContainKey("FLOCI_AZ_PARITY_OVERRIDES_STRICT_TOKENS")
                .doesNotContainKey("FLOCI_AZ_PARITY_OVERRIDES_SUBSCRIPTION_LISTING")
                .doesNotContainKey("FLOCI_AZ_PARITY_OVERRIDES_STRICT_SUBSCRIPTIONS")
                .doesNotContainKey("FLOCI_AZ_PARITY_OVERRIDES_RESOURCE_GROUP_SEMANTICS")
                .doesNotContainKey("FLOCI_AZ_PARITY_OVERRIDES_RESOURCE_GROUP_DELETE")
                .doesNotContainKey("FLOCI_AZ_PARITY_OVERRIDES_STRICT_RESOURCE_GROUPS")
                .doesNotContainKey("FLOCI_AZ_PARITY_OVERRIDES_STRICT_PROVIDERS")
                .doesNotContainKey("FLOCI_AZ_PARITY_OVERRIDES_STRICT_NAMES")
                .doesNotContainKey("FLOCI_AZ_PARITY_OVERRIDES_LOCATION_NORMALIZE")
                .doesNotContainKey("FLOCI_AZ_PARITY_OVERRIDES_STRICT_LOCATIONS")
                .doesNotContainKey("FLOCI_AZ_PARITY_OVERRIDES_TENANT_SCOPING")
                .doesNotContainKey("FLOCI_AZ_PARITY_OVERRIDES_STRICT_SEARCH_KEYS")
                .doesNotContainKey("FLOCI_AZ_PARITY_OVERRIDES_STRICT_STORAGE_KEYS")
                .doesNotContainKey("FLOCI_AZ_PARITY_OVERRIDES_STRICT_DIAGNOSTIC_SETTINGS")
                .doesNotContainKey("FLOCI_AZ_PARITY_OVERRIDES_STRICT_STORAGE_ACCESS");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        customConfig().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_AZ_PARITY", "azure")
                .containsEntry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_TOKENS", "true")
                .containsEntry("FLOCI_AZ_PARITY_OVERRIDES_SUBSCRIPTION_LISTING", "false")
                .containsEntry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_SUBSCRIPTIONS", "true")
                .containsEntry("FLOCI_AZ_PARITY_OVERRIDES_RESOURCE_GROUP_SEMANTICS", "false")
                .containsEntry("FLOCI_AZ_PARITY_OVERRIDES_RESOURCE_GROUP_DELETE", "false")
                .containsEntry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_RESOURCE_GROUPS", "true")
                .containsEntry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_PROVIDERS", "true")
                .containsEntry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_NAMES", "true")
                .containsEntry("FLOCI_AZ_PARITY_OVERRIDES_LOCATION_NORMALIZE", "false")
                .containsEntry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_LOCATIONS", "true")
                .containsEntry("FLOCI_AZ_PARITY_OVERRIDES_TENANT_SCOPING", "false")
                .containsEntry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_SEARCH_KEYS", "true")
                .containsEntry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_STORAGE_KEYS", "false")
                .containsEntry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_DIAGNOSTIC_SETTINGS", "true")
                .containsEntry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_STORAGE_ACCESS", "false");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        ParityConfig copy = customConfig().toBuilder().build();

        assertThat(copy.getLevel()).isEqualTo(ParityConfig.Level.AZURE);
        assertThat(copy.getStrictTokens()).contains(true);
        assertThat(copy.getSubscriptionListing()).contains(false);
        assertThat(copy.getStrictSubscriptions()).contains(true);
        assertThat(copy.getResourceGroupSemantics()).contains(false);
        assertThat(copy.getResourceGroupDelete()).contains(false);
        assertThat(copy.getStrictResourceGroups()).contains(true);
        assertThat(copy.getStrictProviders()).contains(true);
        assertThat(copy.getStrictNames()).contains(true);
        assertThat(copy.getLocationNormalize()).contains(false);
        assertThat(copy.getStrictLocations()).contains(true);
        assertThat(copy.getTenantScoping()).contains(false);
        assertThat(copy.getStrictSearchKeys()).contains(true);
        assertThat(copy.getStrictStorageKeys()).contains(false);
        assertThat(copy.getStrictDiagnosticSettings()).contains(true);
        assertThat(copy.getStrictStorageAccess()).contains(false);
    }

    @Test
    void shouldListNoOverrideEnvVarsByDefault() {
        assertThat(ParityConfig.builder().level(ParityConfig.Level.STRICT).build().getOverrideEnvVars()).isEmpty();
    }

    @Test
    void shouldListEveryOverrideEnvVarThatIsSet() {
        assertThat(customConfig().getOverrideEnvVars()).containsExactly(
                entry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_TOKENS", "true"),
                entry("FLOCI_AZ_PARITY_OVERRIDES_SUBSCRIPTION_LISTING", "false"),
                entry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_SUBSCRIPTIONS", "true"),
                entry("FLOCI_AZ_PARITY_OVERRIDES_RESOURCE_GROUP_SEMANTICS", "false"),
                entry("FLOCI_AZ_PARITY_OVERRIDES_RESOURCE_GROUP_DELETE", "false"),
                entry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_RESOURCE_GROUPS", "true"),
                entry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_PROVIDERS", "true"),
                entry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_NAMES", "true"),
                entry("FLOCI_AZ_PARITY_OVERRIDES_LOCATION_NORMALIZE", "false"),
                entry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_LOCATIONS", "true"),
                entry("FLOCI_AZ_PARITY_OVERRIDES_TENANT_SCOPING", "false"),
                entry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_SEARCH_KEYS", "true"),
                entry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_STORAGE_KEYS", "false"),
                entry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_DIAGNOSTIC_SETTINGS", "true"),
                entry("FLOCI_AZ_PARITY_OVERRIDES_STRICT_STORAGE_ACCESS", "false"));
    }

    private static ParityConfig customConfig() {
        return ParityConfig.builder()
                .level(ParityConfig.Level.AZURE)
                .strictTokens(true)
                .subscriptionListing(false)
                .strictSubscriptions(true)
                .resourceGroupSemantics(false)
                .resourceGroupDelete(false)
                .strictResourceGroups(true)
                .strictProviders(true)
                .strictNames(true)
                .locationNormalize(false)
                .strictLocations(true)
                .tenantScoping(false)
                .strictSearchKeys(true)
                .strictStorageKeys(false)
                .strictDiagnosticSettings(true)
                .strictStorageAccess(false)
                .build();
    }
}
