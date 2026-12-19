package io.floci.testcontainers.az;

import io.floci.testcontainers.core.ControlPlane;
import io.floci.testcontainers.core.testing.TestImages;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks the control plane against both pinned images of Floci Azure: the contract image answers on {@code /_floci},
 * the pre-contract image is detected and served from its legacy paths for the rest of the container's life. Each
 * test starts, waits until ready, resets and reads the TLS certificate.
 */
@Tag("integration")
class ControlPlaneFallbackTest {

    @Test
    void shouldUseContractPathsOnContractImage() {
        assertControlPlane(TestImages.pinnedImage(FlociAzContainer.DESCRIPTOR), ControlPlane.Mode.CONTRACT);
    }

    @Test
    void shouldFallBackToLegacyPathsOnPreContractImage() {
        assertControlPlane(TestImages.preContractImage(FlociAzContainer.DESCRIPTOR), ControlPlane.Mode.LEGACY);
    }

    private static void assertControlPlane(String image, ControlPlane.Mode expectedMode) {
        try (FlociAzContainer container = new FlociAzContainer(image)
                .withDedicatedNetwork()
                .withTlsConfig(c -> c.enabled(true))) {
            container.start();

            container.reset();
            container.reset();
            // Both images serve /_floci/health; the first reset finds /_floci/state/reset or falls back to the
            // legacy /_admin/reset (204)
            assertThat(container.getControlPlane().getMode()).isEqualTo(expectedMode);
            assertThat(container.getTlsCertificate()).contains("-----BEGIN CERTIFICATE-----");
            assertThat(container.getControlPlane().getMode()).isEqualTo(expectedMode);
        }
    }
}
