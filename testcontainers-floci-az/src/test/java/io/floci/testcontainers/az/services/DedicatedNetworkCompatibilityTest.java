package io.floci.testcontainers.az.services;

import io.floci.testcontainers.az.FlociAzContainer;
import io.floci.testcontainers.core.testing.NetworkCompatibility;
import io.floci.testcontainers.core.testing.TestImages;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
class DedicatedNetworkCompatibilityTest {
    @Test
    void legacyRedisChildJoinsTheDedicatedNetwork() throws Exception {
        try (FlociAzContainer floci = new FlociAzContainer(TestImages.preContractImage(FlociAzContainer.DESCRIPTOR))
                .disableAllServices().withRedisConfig(config -> config.enabled(true).mocked(false)).withDedicatedNetwork()) {
            floci.start();
            Set<String> before = NetworkCompatibility.containerIds();
            String name = "network-" + UUID.randomUUID().toString().substring(0, 8);
            URI cache = URI.create(floci.getEndpoint() + "/subscriptions/00000000-0000-0000-0000-000000000001"
                    + "/resourceGroups/rg/providers/Microsoft.Cache/redis/" + name + "?api-version=2024-03-01");
            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(HttpRequest.newBuilder(cache)
                    .header("Content-Type", "application/json").PUT(HttpRequest.BodyPublishers.ofString(
                            "{\"location\":\"eastus\",\"properties\":{\"sku\":{\"name\":\"Basic\",\"family\":\"C\",\"capacity\":0}}}"))
                    .build(), HttpResponse.BodyHandlers.ofString());
            try {
                assertThat(response.statusCode()).as(response.body()).isBetween(200, 299);
                NetworkCompatibility.assertNewChildrenUseNetwork(before, floci,
                        image -> image.contains("valkey") || image.startsWith("redis:"));
            } finally {
                HttpResponse<String> deleted = client.send(HttpRequest.newBuilder(cache).DELETE().build(), HttpResponse.BodyHandlers.ofString());
                assertThat(deleted.statusCode()).as(deleted.body()).isBetween(200, 299);
            }
        }
    }
}
