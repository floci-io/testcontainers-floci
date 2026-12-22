package io.floci.testcontainers.oci.config;

import org.testcontainers.containers.Container;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * Authentication settings of the Floci OCI server.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * AuthConfig config = AuthConfig.builder()
 *     .requireSignature(true)
 *     .signatureVerification(AuthConfig.SignatureVerification.STRICT)
 *     .trustedPublicKeys(List.of("/keys/admin.pem"))
 *     .build();
 * }</pre>
 */
public class AuthConfig {

    private static final boolean DEFAULT_REQUIRE_SIGNATURE = false;
    private static final SignatureVerification DEFAULT_SIGNATURE_VERIFICATION = SignatureVerification.OFF;

    private final boolean requireSignature;
    private final SignatureVerification signatureVerification;
    private final List<String> trustedPublicKeys;

    private AuthConfig(Builder builder) {
        this.requireSignature = builder.requireSignature;
        this.signatureVerification = builder.signatureVerification;
        this.trustedPublicKeys = builder.trustedPublicKeys;
    }

    /**
     * Returns a new {@link Builder} for this configuration.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns a new {@link Builder} for this configuration, initialized with the current
     * values of this instance.
     *
     * @return a new builder pre-populated with this configuration's values
     */
    public Builder toBuilder() {
        return new Builder(this);
    }

    /**
     * Returns whether requests without a structurally valid OCI Signature {@code Authorization} header are
     * rejected with {@code 401 NotAuthenticated}. Whether the signature itself is checked is
     * {@link #getSignatureVerification()}.
     *
     * @return {@code true} if a signature is required
     */
    public boolean isRequireSignature() {
        return requireSignature;
    }

    /**
     * Returns whether and how OCI request signatures are verified.
     *
     * @return the signature verification mode
     */
    public SignatureVerification getSignatureVerification() {
        return signatureVerification;
    }

    /**
     * Returns the paths, inside the container, of the PEM files whose RSA key verifies any API key in
     * {@link SignatureVerification#STRICT} mode, or empty to trust no key up front.
     *
     * @return the paths of the trusted keys
     */
    public Optional<List<String>> getTrustedPublicKeys() {
        return Optional.ofNullable(trustedPublicKeys);
    }

    /**
     * Applies this authentication configuration to the given container by setting
     * the appropriate environment variables.
     *
     * @param container the container to configure
     */
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_OCI_AUTH_REQUIRE_SIGNATURE", String.valueOf(requireSignature));
        container.withEnv("FLOCI_OCI_AUTH_SIGNATURE_VERIFICATION", signatureVerification.getValue());
        if (trustedPublicKeys != null) {
            container.withEnv("FLOCI_OCI_AUTH_TRUSTED_PUBLIC_KEYS", String.join(",", trustedPublicKeys));
        }
    }

    /**
     * Whether and how Floci OCI verifies the RSA signature of OCI requests. A failed verification is
     * {@code 401 NotAuthenticated}.
     */
    public enum SignatureVerification {
        /**
         * The signature is only parsed for tenancy and user context, never verified, so any locally generated
         * key works.
         */
        OFF,
        /**
         * Security tokens, and API keys that were uploaded via Identity's {@code UploadApiKey} or are trusted (see
         * {@link Builder#trustedPublicKeys(List)}), must verify; a request signed with an unknown API key passes
         * unverified.
         */
        KNOWN_KEYS,
        /**
         * Every API key must be known and verify, and an OCIR {@code docker login} takes an Identity auth token as
         * its password. The first API key is uploaded with a key from {@link Builder#trustedPublicKeys(List)}.
         */
        STRICT;

        /**
         * Returns the value Floci OCI expects, e.g. {@code known-keys}.
         *
         * @return the configuration value
         */
        public String getValue() {
            return name().toLowerCase(Locale.ROOT).replace('_', '-');
        }
    }

    /**
     * Builder for {@link AuthConfig}.
     */
    public static class Builder {

        private boolean requireSignature = DEFAULT_REQUIRE_SIGNATURE;
        private SignatureVerification signatureVerification = DEFAULT_SIGNATURE_VERIFICATION;
        private List<String> trustedPublicKeys;

        private Builder() {
            // Allow instantiation only via AuthConfig.builder()
        }

        private Builder(AuthConfig instance) {
            this.requireSignature = instance.requireSignature;
            this.signatureVerification = instance.signatureVerification;
            this.trustedPublicKeys = instance.trustedPublicKeys;
        }

        /**
         * Sets whether requests without a structurally valid OCI Signature {@code Authorization} header are
         * rejected with {@code 401 NotAuthenticated}. Whether the signature itself is checked is set by
         * {@link #signatureVerification(SignatureVerification)}; by default it is only parsed for tenancy and user
         * context, so any locally generated key works. Object Storage pre-authenticated requests and the
         * {@code /_floci} control plane are exempt; images before 0.7.0 also reject unsigned requests to their own
         * {@code /_floci-oci/...} endpoints (e.g. health) while this is enabled.
         *
         * @param requireSignature {@code true} to require signed requests (default {@value DEFAULT_REQUIRE_SIGNATURE})
         * @return this builder
         */
        public Builder requireSignature(boolean requireSignature) {
            this.requireSignature = requireSignature;
            return this;
        }

        /**
         * Sets whether and how OCI request signatures are verified: {@link SignatureVerification#OFF} only parses
         * them, {@link SignatureVerification#KNOWN_KEYS} verifies security tokens and uploaded or trusted API keys
         * but lets unknown keys pass, {@link SignatureVerification#STRICT} also rejects unknown keys. A failure is
         * {@code 401 NotAuthenticated}. Supported by Floci OCI 0.8.0 and later.
         *
         * @param signatureVerification the verification mode (default {@code OFF})
         * @return this builder
         */
        public Builder signatureVerification(SignatureVerification signatureVerification) {
            this.signatureVerification = Objects.requireNonNull(signatureVerification, "signatureVerification");
            return this;
        }

        /**
         * Sets the paths, inside the container, of PEM files whose RSA key verifies any API-key {@code keyId} with
         * its fingerprint, whatever tenancy and user it names: how the first {@code UploadApiKey} is signed in
         * {@link SignatureVerification#STRICT} mode. A private key file is accepted too; only its public half is
         * used. Copy the files into the container, e.g. with
         * {@code withCopyFileToContainer(MountableFile.forHostPath(key), "/keys/admin.pem")}. Supported by Floci OCI
         * 0.8.0 and later.
         *
         * @param trustedPublicKeys the paths of the key files in the container, or {@code null} to trust no key up
         *                          front (default)
         * @return this builder
         */
        public Builder trustedPublicKeys(List<String> trustedPublicKeys) {
            this.trustedPublicKeys = trustedPublicKeys == null ? null : List.copyOf(trustedPublicKeys);
            return this;
        }

        /**
         * Creates an immutable {@link AuthConfig} from this builder.
         *
         * @return the authentication configuration
         */
        public AuthConfig build() {
            return new AuthConfig(this);
        }
    }
}
