package io.floci.testcontainers.oci;

import io.floci.testcontainers.core.testing.TestImages;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testcontainers.images.builder.Transferable;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
class HookReadinessTest {
    @Test
    void shouldWaitForTheReadyHookBeforeReturningFromStart() throws Exception {
        try (FlociOciContainer container = new FlociOciContainer(TestImages.pinnedImage(FlociOciContainer.DESCRIPTOR))
                .disableAllServices()) {
            container.withCopyToContainer(Transferable.of("""
                    #!/bin/sh
                    set -eu
                    sleep 2
                    touch /tmp/testcontainers-ready-hook-completed
                    """, 0755), "/etc/floci-oci/init/ready.d/01-delayed.sh");
            container.start();
            assertThat(container.execInContainer("test", "-f", "/tmp/testcontainers-ready-hook-completed")
                    .getExitCode()).isZero();
        }
    }
}
