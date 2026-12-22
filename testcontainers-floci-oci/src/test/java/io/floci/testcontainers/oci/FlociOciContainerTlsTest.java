package io.floci.testcontainers.oci;

import io.floci.testcontainers.core.testing.TestImages;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static io.floci.testcontainers.oci.TestTls.sslContextTrusting;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FlociOciContainerTlsTest {

    private static final String IMAGE = TestImages.pinnedImage(FlociOciContainer.DESCRIPTOR);

    @Test
    void shouldStoreTlsConfigOnContainer() {
        try (FlociOciContainer container = new FlociOciContainer()) {
            container.withTlsConfig(c -> c.enabled(true));

            assertThat(container.getTlsConfig().isEnabled()).isTrue();
        }
    }

    @Test
    void shouldKeepTlsConfigWhenAllServicesAreDisabled() {
        try (FlociOciContainer container = new FlociOciContainer()) {
            container.withTlsConfig(c -> c.enabled(true)).disableAllServices();

            assertThat(container.getEnvMap()).containsEntry("FLOCI_OCI_TLS_ENABLED", "true");
        }
    }

    @Test
    void shouldFailToReadCertificateWhenTlsIsDisabled() {
        try (FlociOciContainer container = new FlociOciContainer()) {
            assertThatThrownBy(container::getTlsCertificate)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("TLS is not enabled");
        }
    }

    @Test
    void shouldDecideTlsFromFinalEnvironment() {
        try (FlociOciContainer container = new FlociOciContainer()) {
            container.withTlsConfig(c -> c.enabled(true)).withEnv("FLOCI_OCI_TLS_ENABLED", "false");

            assertThatThrownBy(container::getTlsCertificate)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("TLS is not enabled");
        }
    }

    @Test
    void shouldTreatTlsEnabledViaEnvAsEnabled() {
        try (FlociOciContainer container = new FlociOciContainer()) {
            container.withEnv("FLOCI_OCI_TLS_ENABLED", "true");

            // Not started, so fetching fails, but not on the TLS check
            assertThatThrownBy(container::getTlsCertificate)
                    .satisfies(e -> assertThat(e).hasMessageNotContaining("TLS is not enabled"));
        }
    }

    @Test
    @Tag("integration")
    void shouldServeHttpsWithTrustedCertificate() throws Exception {
        try (FlociOciContainer container = new FlociOciContainer(IMAGE)
                .withTlsConfig(c -> c.enabled(true))) {
            container.start();

            HttpClient httpsClient = HttpClient.newBuilder()
                    .sslContext(sslContextTrusting(container.getTlsCertificate()))
                    .build();
            HttpResponse<String> response = httpsClient.send(
                    HttpRequest.newBuilder(URI.create(container.getEndpoint() + "/_floci/health")).build(),
                    HttpResponse.BodyHandlers.ofString());

            assertThat(container.getEndpoint()).startsWith("https://");
            assertThat(response.statusCode()).isEqualTo(200);
        }
    }

}
