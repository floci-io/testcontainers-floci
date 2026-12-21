package io.floci.testcontainers.oci;

import io.floci.testcontainers.core.ControlPlane;
import io.floci.testcontainers.core.testing.TestImages;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks the control plane against both pinned images of Floci OCI: the contract image answers on {@code /_floci},
 * the pre-contract image is detected and served from its legacy paths for the rest of the container's life. Each
 * test starts, waits until ready, resets and reads the TLS certificate.
 */
@Tag("integration")
class ControlPlaneFallbackTest {

    @Test
    void shouldUseContractPathsOnContractImage() {
        assertControlPlane(TestImages.pinnedImage(FlociOciContainer.DESCRIPTOR), ControlPlane.Mode.CONTRACT);
    }

    @Test
    void shouldFallBackToLegacyPathsOnPreContractImage() {
        assertControlPlane(TestImages.preContractImage(FlociOciContainer.DESCRIPTOR), ControlPlane.Mode.LEGACY);
    }

    private static void assertControlPlane(String image, ControlPlane.Mode expectedMode) {
        try (FlociOciContainer container = new FlociOciContainer(image)
                .withDedicatedNetwork()
                .withTlsConfig(c -> c.enabled(true))) {
            container.start();
            // The readiness wait detects the image by its answer on /_floci/health
            assertThat(container.getControlPlane().getMode()).isEqualTo(expectedMode);
            container.reset();
            container.reset();

            assertThat(container.getTlsCertificate()).contains("-----BEGIN CERTIFICATE-----");
            assertThat(container.getControlPlane().getMode()).isEqualTo(expectedMode);
        }
    }
}
