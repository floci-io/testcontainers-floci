package io.floci.testcontainers.az.services;

import io.floci.testcontainers.az.FlociAzContainer;
import io.floci.testcontainers.az.config.ParityConfig;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ArmServiceTest extends AbstractServiceTest {

    @Test
    void shouldListDefaultSubscription() {
        RestResponse response = rest("GET", "/subscriptions?api-version=2022-12-01", null);

        assertThat(response.status()).as(response.toString()).isEqualTo(200);
        assertThat(response.json().path("value").path(0).path("subscriptionId").asText()).isEqualTo(floci.getSubscriptionId());
    }

    @Test
    void shouldListConfiguredSubscription() {
        try (FlociAzContainer armFloci = new FlociAzContainer(IMAGE)
                .disableAllServices()
                .withArmConfig(c -> c.enabled(true).defaultSubscriptionId("22222222-2222-2222-2222-222222222222"))) {
            armFloci.start();

            RestResponse response = rest(armFloci, "GET", "/subscriptions?api-version=2022-12-01", null);

            assertThat(response.json().path("value").path(0).path("subscriptionId").asText())
                    .isEqualTo(armFloci.getSubscriptionId())
                    .isEqualTo("22222222-2222-2222-2222-222222222222");
        }
    }

    @Test
    void shouldListConfiguredTenantsAndSubscriptions() {
        String tenantId = "11111111-0000-0000-0000-000000000000";
        String subscriptionId = "33333333-0000-0000-0000-000000000000";
        try (FlociAzContainer armFloci = new FlociAzContainer(IMAGE)
                .disableAllServices()
                .withArmConfig(c -> c.enabled(true))
                .withDirectoryConfig(c -> c
                        .tenant(tenantId, t -> t.displayName("Contoso").defaultDomain("contoso.example"))
                        .subscription(subscriptionId, s -> s.tenantId(tenantId).displayName("contoso-dev")))) {
            armFloci.start();

            RestResponse tenants = rest(armFloci, "GET", "/tenants?api-version=2022-12-01", null);
            RestResponse subscription = rest(armFloci, "GET", "/subscriptions/" + subscriptionId + "?api-version=2022-12-01", null);

            assertThat(tenants.status()).as(tenants.toString()).isEqualTo(200);
            assertThat(tenants.json().path("value").findValuesAsText("tenantId")).contains(tenantId);
            assertThat(tenants.json().path("value").findValuesAsText("displayName")).contains("Contoso");
            assertThat(subscription.status()).as(subscription.toString()).isEqualTo(200);
            assertThat(subscription.json().path("displayName").asText()).isEqualTo("contoso-dev");
            assertThat(subscription.json().path("tenantId").asText()).isEqualTo(tenantId);
        }
    }

    @Test
    void shouldApplyConfiguredDefaultLocationOfCloud() {
        try (FlociAzContainer armFloci = new FlociAzContainer(IMAGE)
                .disableAllServices()
                .withArmConfig(c -> c.enabled(true))
                .withDirectoryConfig(c -> c.defaultLocation("AzureCloud", "westeurope"))) {
            armFloci.start();

            RestResponse created = rest(armFloci, "PUT",
                    "/subscriptions/" + armFloci.getSubscriptionId() + "/resourceGroups/rg?api-version=2021-04-01", "{}");

            assertThat(created.isSuccessful()).as(created.toString()).isTrue();
            assertThat(created.json().path("location").asText()).isEqualTo("westeurope");
        }
    }

    @Test
    void shouldRefuseUnknownSubscriptionWithStrictParity() {
        // Strict parity also validates ARM bearer tokens (floci-az 0.18.0+), as Azure does, so the request
        // carries a real token from the emulator's Entra endpoint instead of a placeholder.
        try (FlociAzContainer armFloci = new FlociAzContainer(IMAGE)
                .disableAllServices()
                .withArmConfig(c -> c.enabled(true))
                .withEntraConfig(c -> c.enabled(true))
                .withParityConfig(c -> c.level(ParityConfig.Level.STRICT))) {
            armFloci.start();
            // The strict level also refuses ARM requests without a valid Entra token, so use a real one
            // of the seeded dev app
            RestResponse token = restForm(armFloci, "/organizations/oauth2/v2.0/token",
                    "grant_type=client_credentials&client_id=11111111-1111-1111-1111-111111111111"
                            + "&client_secret=floci-az-dev-secret&scope=https%3A%2F%2Fmanagement.azure.com%2F.default");
            assertThat(token.status()).as(token.toString()).isEqualTo(200);

            RestResponse token = restForm(armFloci, "/organizations/oauth2/v2.0/token",
                    "grant_type=client_credentials&client_id=my-app&client_secret=secret"
                            + "&scope=https%3A%2F%2Fmanagement.azure.com%2F.default");
            assertThat(token.status()).as(token.toString()).isEqualTo(200);

            RestResponse response = rest(armFloci, "GET",
                    "/subscriptions/55555555-0000-0000-0000-000000000000?api-version=2022-12-01", null,
                    token.json().path("access_token").asText());

            assertThat(response.status()).as(response.toString()).isEqualTo(404);
            assertThat(response.json().path("error").path("code").asText()).isEqualTo("SubscriptionNotFound");
        }
    }

    @Test
    void shouldAcceptAnyTokenWhenStrictTokensAreOverriddenOff() {
        try (FlociAzContainer armFloci = new FlociAzContainer(IMAGE)
                .disableAllServices()
                .withArmConfig(c -> c.enabled(true))
                .withParityConfig(c -> c.level(ParityConfig.Level.STRICT).strictTokens(false))) {
            armFloci.start();

            RestResponse response = rest(armFloci, "GET",
                    "/subscriptions/55555555-0000-0000-0000-000000000000?api-version=2022-12-01", null);

            // The opaque test token passes, while the rest of the strict level still applies
            assertThat(response.status()).as(response.toString()).isEqualTo(404);
            assertThat(response.json().path("error").path("code").asText()).isEqualTo("SubscriptionNotFound");
        }
    }

    @Test
    void shouldApplyParityOverrideOnTopOfLevel() {
        try (FlociAzContainer armFloci = new FlociAzContainer(IMAGE)
                .disableAllServices()
                .withArmConfig(c -> c.enabled(true))
                .withParityConfig(c -> c.resourceGroupSemantics(true))) {
            armFloci.start();
            String resourceGroup = "/subscriptions/" + armFloci.getSubscriptionId() + "/resourceGroups/rg?api-version=2021-04-01";

            RestResponse created = rest(armFloci, "PUT", resourceGroup, "{\"location\":\"eastus\"}");
            RestResponse updated = rest(armFloci, "PUT", resourceGroup, "{\"location\":\"eastus\"}");
            RestResponse unknown = rest(armFloci, "GET",
                    "/subscriptions/55555555-0000-0000-0000-000000000000?api-version=2022-12-01", null);

            // Azure's resource-group semantics answer a re-PUT with 200, while the compat level keeps
            // registering unknown subscriptions on first use
            assertThat(created.status()).as(created.toString()).isEqualTo(201);
            assertThat(updated.status()).as(updated.toString()).isEqualTo(200);
            assertThat(unknown.status()).as(unknown.toString()).isEqualTo(200);
        }
    }
}
