package io.floci.testcontainers;

import io.floci.testcontainers.core.ControlPlane;
import io.floci.testcontainers.core.testing.TestImages;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks the control plane against both pinned images of Floci (AWS): the contract image answers on {@code /_floci},
 * the pre-contract image is detected and served from its legacy paths for the rest of the container's life. Each
 * test starts, waits until ready, resets and reads the TLS certificate.
 */
@Tag("integration")
class ControlPlaneFallbackTest {

    @Test
    void shouldUseContractPathsOnContractImage() {
        assertControlPlane(TestImages.pinnedImage(FlociContainer.DESCRIPTOR), ControlPlane.Mode.CONTRACT);
    }

    @Test
    void shouldFallBackToLegacyPathsOnPreContractImage() {
        assertControlPlane(TestImages.preContractImage(FlociContainer.DESCRIPTOR), ControlPlane.Mode.LEGACY);
    }

    @Test
    void shouldReadCertificateWhenTlsIsEnabledViaEnv() {
        assertCertificateWithTlsFromEnv(TestImages.pinnedImage(FlociContainer.DESCRIPTOR), ControlPlane.Mode.CONTRACT);
    }

    @Test
    void shouldReadLegacyCertificateWhenTlsIsEnabledViaEnvOnPreContractImage() {
        assertCertificateWithTlsFromEnv(TestImages.preContractImage(FlociContainer.DESCRIPTOR), ControlPlane.Mode.LEGACY);
    }

    private static void assertCertificateWithTlsFromEnv(String image, ControlPlane.Mode expectedMode) {
        try (FlociContainer container = new FlociContainer(image).withEnv("FLOCI_TLS_ENABLED", "true")) {
            container.start();

            assertThat(container.getTlsCertificate()).contains("-----BEGIN CERTIFICATE-----");
            assertThat(container.getControlPlane().getMode()).isEqualTo(expectedMode);
        }
    }

    private static void assertControlPlane(String image, ControlPlane.Mode expectedMode) {
        try (FlociContainer container = new FlociContainer(image)
                .withDedicatedNetwork()
                .withTlsConfig(c -> c.enabled(true))) {
            container.start();

            container.reset();
            container.reset();
            // Both images serve /_floci/health, /_floci/init and /_floci/state/reset; only the TLS certificate
            // path tells them apart
            assertThat(container.getControlPlane().getMode()).isEqualTo(ControlPlane.Mode.UNDETECTED);
            assertThat(container.getTlsCertificate()).contains("-----BEGIN CERTIFICATE-----");
            assertThat(container.getControlPlane().getMode()).isEqualTo(expectedMode);
        }
    }
}
