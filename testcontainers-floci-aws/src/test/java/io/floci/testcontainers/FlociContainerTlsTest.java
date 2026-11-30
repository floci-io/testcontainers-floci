package io.floci.testcontainers;

import io.floci.testcontainers.core.testing.TestImages;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.DefaultClientTlsStrategy;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.TrustAllStrategy;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.net.ssl.SSLContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FlociContainerTlsTest {

    private static final String IMAGE = TestImages.pinnedImage(FlociContainer.DESCRIPTOR);

    @Test
    void shouldStoreTlsConfigOnContainer() {
        try (FlociContainer container = new FlociContainer()) {
            container.withTlsConfig(c -> c.enabled(true));

            assertThat(container.getTlsConfig().isEnabled()).isTrue();
        }
    }

    @Test
    void shouldFailToReadCertificateWhenTlsIsDisabled() {
        try (FlociContainer container = new FlociContainer()) {
            assertThatThrownBy(container::getTlsCertificate)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("TLS is not enabled");
        }
    }

    @Test
    void shouldDecideTlsFromFinalEnvironment() {
        try (FlociContainer container = new FlociContainer()) {
            container.withTlsConfig(c -> c.enabled(true)).withEnv("FLOCI_TLS_ENABLED", "false");

            assertThatThrownBy(container::getTlsCertificate)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("TLS is not enabled");
        }
    }

    @Test
    void shouldTreatTlsEnabledViaEnvAsEnabled() {
        try (FlociContainer container = new FlociContainer()) {
            container.withEnv("FLOCI_TLS_ENABLED", "true");

            // Not started, so fetching fails, but not on the TLS check
            assertThatThrownBy(container::getTlsCertificate)
                    .satisfies(e -> assertThat(e).hasMessageNotContaining("TLS is not enabled"));
        }
    }

    @Test
    @Tag("integration")
    void shouldReachHealthCheckViaHttpsWhenTlsEnabled() throws Exception {
        SSLContext sslContext = SSLContextBuilder.create()
                .loadTrustMaterial(TrustAllStrategy.INSTANCE)
                .build();

        var connectionManager = PoolingHttpClientConnectionManagerBuilder.create()
                .setTlsSocketStrategy(new DefaultClientTlsStrategy(sslContext, NoopHostnameVerifier.INSTANCE))
                .build();

        try (FlociContainer container = new FlociContainer(IMAGE);
             CloseableHttpClient httpClient = HttpClients.custom()
                     .setConnectionManager(connectionManager)
                     .build()) {

            container.withTlsConfig(c -> c.enabled(true));
            container.start();

            String httpsUrl = String.format("https://%s:%d/_floci/health",
                    container.getHost(), container.getMappedPort(FlociContainer.PORT));

            httpClient.execute(new HttpGet(httpsUrl), response ->
                    assertThat(response.getCode()).isEqualTo(200)
            );
        }
    }
}
