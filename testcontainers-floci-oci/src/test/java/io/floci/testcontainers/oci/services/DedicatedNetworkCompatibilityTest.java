package io.floci.testcontainers.oci.services;

import com.oracle.bmc.http.signing.DefaultRequestSigner;
import com.oracle.bmc.http.signing.RequestSigner;
import com.oracle.bmc.util.StreamUtils;
import io.floci.testcontainers.core.testing.NetworkCompatibility;
import io.floci.testcontainers.core.testing.TestImages;
import io.floci.testcontainers.oci.FlociOciContainer;
import io.floci.testcontainers.oci.TestAuthenticationProviders;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testcontainers.images.builder.ImageFromDockerfile;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
class DedicatedNetworkCompatibilityTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    @Test
    void legacyFnServerJoinsTheDedicatedNetwork() throws Exception {
        String image = new ImageFromDockerfile("testcontainers-floci-oci-fn-network")
                .withFileFromClasspath("Dockerfile", "fn-hello/Dockerfile")
                .withFileFromClasspath("func.py", "fn-hello/func.py").get();
        try (FlociOciContainer floci = new FlociOciContainer(TestImages.preContractImage(FlociOciContainer.DESCRIPTOR))
                .disableAllServices().withFunctionsConfig(config -> config.enabled(true)).withDedicatedNetwork()) {
            floci.start();
            Set<String> before = NetworkCompatibility.containerIds();
            RequestSigner signer = DefaultRequestSigner.createRequestSigner(TestAuthenticationProviders.forContainer(floci));
            // Use the legacy REST version; the current SDK emits /20260325, unavailable on this image.
            // Legacy Functions stores subnet OCIDs as opaque metadata and has no VCN prerequisite API.
            String app = JSON.readTree(request(floci, signer, "POST", "/applications", JSON.writeValueAsString(Map.of(
                    "compartmentId", floci.getTenancyId(), "displayName", "network-" + System.nanoTime(),
                    "subnetIds", List.of("ocid1.subnet.oc1..networkcompatibility"))))).path("id").asText();
            assertThat(app).isNotBlank();
            try {
                String function = JSON.readTree(request(floci, signer, "POST", "/functions", JSON.writeValueAsString(Map.of(
                        "applicationId", app, "displayName", "network", "memoryInMBs", 128,
                        "image", image)))).path("id").asText();
                assertThat(function).isNotBlank();
                try {
                    String result = request(floci, signer, "POST", "/functions/" + function + "/actions/invoke",
                            "{\"name\":\"testcontainers\"}");
                    assertThat(result).contains("Hello testcontainers");
                    NetworkCompatibility.assertNewChildrenUseNetwork(before, floci,
                            childImage -> childImage.contains("fnserver"));
                } finally {
                    request(floci, signer, "DELETE", "/functions/" + function, null);
                }
            } finally {
                request(floci, signer, "DELETE", "/applications/" + app, null);
            }
        }
    }

    private static String request(FlociOciContainer floci, RequestSigner signer,
                                  String method, String path, String body) throws Exception {
        URI uri = URI.create(floci.getEndpoint() + "/20181201" + path);
        byte[] bytes = body == null ? null : body.getBytes(StandardCharsets.UTF_8);
        Map<String, List<String>> headers = new HashMap<>();
        if (body != null) {
            headers.put("content-type", List.of("application/json"));
        }
        Map<String, String> signed = signer.signRequest(uri, method, headers,
                bytes == null ? null : StreamUtils.createByteArrayInputStream(bytes));
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri).timeout(Duration.ofMinutes(3)).method(method,
                bytes == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofByteArray(bytes));
        signed.forEach((name, value) -> {
            // These signed values are supplied identically by the JDK HTTP client.
            if (!"host".equalsIgnoreCase(name) && !"content-length".equalsIgnoreCase(name)) {
                builder.header(name, value);
            }
        });
        HttpResponse<String> response = HTTP.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).as("%s %s: %s", method, path, response.body()).isBetween(200, 299);
        return response.body();
    }
}
