package io.floci.testcontainers.az.services;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class IotHubServiceTest extends AbstractServiceTest {

    private static final String API_VERSION = "?api-version=2023-06-30";

    @Test
    void shouldCreateIotHubWithAccessPolicies() {
        String name = "hub-" + UUID.randomUUID().toString().substring(0, 8);
        String hubPath = createResourceGroup() + "/providers/Microsoft.Devices/IotHubs/" + name;

        RestResponse created = rest("PUT", hubPath + API_VERSION, """
                {"location": "eastus", "sku": {"name": "S1", "capacity": 1}}
                """);
        RestResponse fetched = rest("GET", hubPath + API_VERSION, null);
        RestResponse keys = rest("POST", hubPath + "/listkeys" + API_VERSION, null);
        RestResponse deleted = rest("DELETE", hubPath + API_VERSION, null);

        assertThat(created.isSuccessful()).as(created.toString()).isTrue();
        assertThat(fetched.status()).as(fetched.toString()).isEqualTo(200);
        assertThat(fetched.json().path("properties").path("state").asText()).isEqualTo("Active");
        assertThat(fetched.json().path("properties").path("hostName").asText()).isEqualTo(name + ".azure-devices.net");
        assertThat(keys.status()).as(keys.toString()).isEqualTo(200);
        assertThat(keys.json().path("value").findValuesAsText("keyName"))
                .contains("iothubowner", "service", "device", "registryRead", "registryReadWrite");
        assertThat(keys.json().path("value").findValuesAsText("primaryKey")).allMatch(key -> !key.isBlank());
        assertThat(deleted.isSuccessful()).as(deleted.toString()).isTrue();
    }
}
