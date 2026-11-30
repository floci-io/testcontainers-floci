package io.floci.testcontainers.core.testing;

import io.floci.testcontainers.core.CloudDescriptor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

class TestImagesTest {

    private String callerOverride;

    @BeforeEach
    void clearOverride() {
        callerOverride = System.clearProperty(TestImages.TAG_OVERRIDE_PROPERTY);
    }

    @AfterEach
    void restoreOverride() {
        if (callerOverride == null) {
            System.clearProperty(TestImages.TAG_OVERRIDE_PROPERTY);
        } else {
            System.setProperty(TestImages.TAG_OVERRIDE_PROPERTY, callerOverride);
        }
    }

    @Test
    void shouldReturnPinnedImageOfEveryCloud() {
        for (String image : new String[]{"floci/floci", "floci/floci-az", "floci/floci-gcp", "floci/floci-oci"}) {
            assertThat(TestImages.pinnedImage(descriptor(image)))
                    .startsWith(image + ":")
                    .doesNotEndWith(":latest")
                    .doesNotEndWith(":nightly");
        }
    }

    @Test
    void shouldReturnOlderPreContractImageOfEveryCloud() {
        for (String image : new String[]{"floci/floci", "floci/floci-az", "floci/floci-gcp", "floci/floci-oci"}) {
            String contract = TestImages.pinnedImage(descriptor(image));
            String preContract = TestImages.preContractImage(descriptor(image));

            assertThat(preContract).startsWith(image + ":").isNotEqualTo(contract);
        }
    }

    @Test
    void shouldNotOverridePreContractTag() {
        System.setProperty(TestImages.TAG_OVERRIDE_PROPERTY, "nightly");

        assertThat(TestImages.preContractImage(descriptor("floci/floci-az"))).doesNotEndWith(":nightly");
    }

    @Test
    void shouldParseSetsAndPutUnheadedLinesIntoContractSet(@TempDir Path directory) throws IOException {
        Path file = directory.resolve("docker-images.txt");
        Files.writeString(file, "# comment\nfloci/floci:1.0.0\n\n[pre-contract]\nfloci/floci:0.9.0\n");

        assertThat(TestImages.parse(file)).containsExactly(
                entry(TestImages.CONTRACT_SET, Map.of("floci/floci", "floci/floci:1.0.0")),
                entry(TestImages.PRE_CONTRACT_SET, Map.of("floci/floci", "floci/floci:0.9.0")));
    }

    @Test
    void shouldRejectDuplicateImageInOneSet(@TempDir Path directory) throws IOException {
        Path file = directory.resolve("docker-images.txt");
        Files.writeString(file, "[contract]\nfloci/floci:1.0.0\nfloci/floci:1.1.0\n");

        assertThatThrownBy(() -> TestImages.parse(file))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("twice");
    }

    @Test
    void shouldReplaceTagWithOverride() {
        System.setProperty(TestImages.TAG_OVERRIDE_PROPERTY, "nightly");

        assertThat(TestImages.pinnedImage(descriptor("floci/floci-az"))).isEqualTo("floci/floci-az:nightly");
    }

    @Test
    void shouldRejectUnlistedImage() {
        assertThatThrownBy(() -> TestImages.pinnedImage(descriptor("floci/floci-unknown")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("floci/floci-unknown");
    }

    private static CloudDescriptor descriptor(String image) {
        return CloudDescriptor.builder()
                .name("test")
                .image(image)
                .port(1)
                .envPrefix("FLOCI_TEST_")
                .healthPath("/health")
                .resetPath("/reset")
                .logLevelEnvVar("LOG")
                .networkEnvVar("NET")
                .resourceNamespaceEnvVar("NS")
                .tlsHttpsPortEnvVar("HTTPS")
                .build();
    }
}
