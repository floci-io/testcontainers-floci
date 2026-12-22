package io.floci.testcontainers.oci.config;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import java.util.List;

import static io.floci.testcontainers.core.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthConfigTest {

    @Test
    void shouldApplyDefaultAuthConfig() {
        AuthConfig config = AuthConfig.builder().build();
        assertThat(config.isRequireSignature()).isFalse();
        assertThat(config.getSignatureVerification()).isEqualTo(AuthConfig.SignatureVerification.OFF);
        assertThat(config.getTrustedPublicKeys()).isEmpty();
    }

    @Test
    void shouldApplyCustomAuthConfig() {
        AuthConfig config = AuthConfig.builder()
                .requireSignature(true)
                .signatureVerification(AuthConfig.SignatureVerification.KNOWN_KEYS)
                .trustedPublicKeys(List.of("/keys/a.pem", "/keys/b.pem"))
                .build();
        assertThat(config.isRequireSignature()).isTrue();
        assertThat(config.getSignatureVerification()).isEqualTo(AuthConfig.SignatureVerification.KNOWN_KEYS);
        assertThat(config.getTrustedPublicKeys()).contains(List.of("/keys/a.pem", "/keys/b.pem"));
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        AuthConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_AUTH_REQUIRE_SIGNATURE", "false")
                .containsEntry("FLOCI_OCI_AUTH_SIGNATURE_VERIFICATION", "off")
                .doesNotContainKey("FLOCI_OCI_AUTH_TRUSTED_PUBLIC_KEYS");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        AuthConfig.builder()
                .requireSignature(true)
                .signatureVerification(AuthConfig.SignatureVerification.KNOWN_KEYS)
                .trustedPublicKeys(List.of("/keys/a.pem", "/keys/b.pem"))
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_AUTH_REQUIRE_SIGNATURE", "true")
                .containsEntry("FLOCI_OCI_AUTH_SIGNATURE_VERIFICATION", "known-keys")
                .containsEntry("FLOCI_OCI_AUTH_TRUSTED_PUBLIC_KEYS", "/keys/a.pem,/keys/b.pem");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        AuthConfig config = AuthConfig.builder()
                .requireSignature(true)
                .signatureVerification(AuthConfig.SignatureVerification.STRICT)
                .trustedPublicKeys(List.of("/keys/a.pem"))
                .build();

        AuthConfig copy = config.toBuilder().build();

        assertThat(copy.isRequireSignature()).isTrue();
        assertThat(copy.getSignatureVerification()).isEqualTo(AuthConfig.SignatureVerification.STRICT);
        assertThat(copy.getTrustedPublicKeys()).contains(List.of("/keys/a.pem"));
    }
    @Test
    void shouldRejectNullVerificationModeAtConfigurationTime() {
        assertThatThrownBy(() -> AuthConfig.builder().signatureVerification(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("signatureVerification");
    }

}
