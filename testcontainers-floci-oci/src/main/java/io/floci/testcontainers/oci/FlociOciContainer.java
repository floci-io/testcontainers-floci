package io.floci.testcontainers.oci;

import io.floci.testcontainers.core.AbstractFlociContainer;
import io.floci.testcontainers.core.CloudDescriptor;
import io.floci.testcontainers.core.ControlPlane;
import io.floci.testcontainers.core.ControlPlanePaths;
import io.floci.testcontainers.oci.config.AuthConfig;
import io.floci.testcontainers.oci.config.TlsConfig;
import io.floci.testcontainers.oci.config.services.*;
import org.testcontainers.utility.DockerImageName;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.StringJoiner;
import java.util.function.Consumer;

/**
 * Testcontainers module for <a href="https://github.com/floci-io/floci-oci">Floci OCI</a> — a
 * free, open-source local Oracle Cloud Infrastructure (OCI) emulator.
 *
 * <p>Starts a Floci OCI container that exposes all emulated OCI services on a single HTTP endpoint.
 * Use {@link #getEndpoint()} as the endpoint of OCI SDK clients, together with {@link #getRegion()}.
 * By default Floci OCI parses, but does not verify, request signatures, so an authentication provider with any
 * locally generated RSA key works (see {@link AuthConfig.Builder#signatureVerification(AuthConfig.SignatureVerification)}).
 *
 * <p>Container-based services (e.g. Streaming, Functions, OKE and the database services) require access to the Docker
 * daemon unless mocked. This module automatically mounts the Docker socket only when at least one currently enabled
 * service actually needs it. Use {@link #withDockerSocket(boolean)} to override this auto-detection.
 *
 * <pre>{@code
 * try (FlociOciContainer floci = new FlociOciContainer()) {
 *     floci.start();
 *     OciConfigProfile profile = floci.getConfigProfile();
 *     ObjectStorageClient client = ObjectStorageClient.builder()
 *         .endpoint(floci.getEndpoint())
 *         .build(new ConfigFileAuthenticationDetailsProvider(profile.writeConfigFile().toString(), profile.getName()));
 * }
 * }</pre>
 */
public class FlociOciContainer extends AbstractFlociContainer<FlociOciContainer> {

    private static final DockerImageName DEFAULT_IMAGE_NAME = DockerImageName.parse("floci/floci-oci");
    private static final String DEFAULT_TAG = "latest";

    /**
     * Port Floci OCI serves all emulated services on.
     */
    public static final int PORT = 4599;

    /**
     * Description of the Floci OCI emulator. Every container starts with {@code FLOCI_OCI_TLS_HTTPS_PORT=0}, so no
     * extra HTTPS listener is bound on 443.
     *
     * <p>Its control plane is the {@code /_floci} contract. Images before 0.7.0 serve health, init and reset under
     * {@code /_floci-oci} instead and have no TLS certificate endpoint; the container detects them by the {@code 404}
     * on {@code /_floci/health} and uses those paths.
     */
    public static final CloudDescriptor DESCRIPTOR = CloudDescriptor.builder()
            .name("oci")
            .image(DEFAULT_IMAGE_NAME.getUnversionedPart())
            .port(PORT)
            .envPrefix("FLOCI_OCI_")
            .legacyControlPlanePaths(ControlPlanePaths.builder()
                    .health("/_floci-oci/health")
                    .init("/_floci-oci/init")
                    .reset("/_floci-oci/state/reset")
                    .build())
            .logLevelEnvVar("QUARKUS_LOG_CATEGORY__IO_FLOCI_OCI__LEVEL")
            .networkEnvVar("FLOCI_OCI_DOCKER_NETWORK")
            .resourceNamespaceEnvVar("FLOCI_OCI_DOCKER_RESOURCE_NAMESPACE")
            .tlsHttpsPortEnvVar("FLOCI_OCI_TLS_HTTPS_PORT")
            .defaultEnv("FLOCI_OCI_TLS_HTTPS_PORT", "0")
            .build();

    private static final ControlPlane.Readiness INIT_READINESS = ControlPlane.Readiness.initReady();
    private static final String NOT_AUTHENTICATED_CODE = "\"NotAuthenticated\"";
    private static final String SELF_SIGNED_CERT_PATH = "/app/data/tls/floci-selfsigned.crt";

    private static final String REGION_ENV_VAR = "FLOCI_OCI_DEFAULT_REGION";
    private static final String REALM_ENV_VAR = "FLOCI_OCI_DEFAULT_REALM";
    private static final String TENANCY_ID_ENV_VAR = "FLOCI_OCI_DEFAULT_TENANCY_ID";
    private static final String NAMESPACE_ENV_VAR = "FLOCI_OCI_DEFAULT_NAMESPACE";

    private static final String DEFAULT_REGION = "us-ashburn-1";
    private static final String DEFAULT_REALM = "oc1";
    private static final String DEFAULT_TENANCY_ID =
            "ocid1.tenancy.oc1..flocilocaltenancy0000000000000000000000000000000000000000";
    private static final String DEFAULT_NAMESPACE = "floci-local";

    private static final String CONFIG_PROFILE_USER_ID = "ocid1.user.oc1..testcontainersfloci";
    private static final int SIGNING_KEY_SIZE = 2048;

    private TlsConfig tlsConfig = TlsConfig.builder().build();
    private static final String TRUSTED_KEYS_ENV = "FLOCI_OCI_AUTH_TRUSTED_PUBLIC_KEYS";
    private static final Set<String> AUTH_ENV_KEYS = Set.of(
            "FLOCI_OCI_AUTH_REQUIRE_SIGNATURE", "FLOCI_OCI_AUTH_SIGNATURE_VERIFICATION", TRUSTED_KEYS_ENV);
    private final Map<String, String> explicitAuthEnv = new HashMap<>();
    private boolean applyingAuthConfig;

    private AuthConfig authConfig = AuthConfig.builder().build();

    // throwaway signing key of getConfigProfile(), generated on first use
    private Path signingKeyFile;
    private String signingKeyFingerprint;

    // Service configs
    private final ServiceConfigRef<IdentityConfig> identityConfig = registerServiceConfig(IdentityConfig.builder().build());
    private final ServiceConfigRef<ObjectStorageConfig> objectStorageConfig = registerServiceConfig(ObjectStorageConfig.builder().build());
    private final ServiceConfigRef<QueueConfig> queueConfig = registerServiceConfig(QueueConfig.builder().build());
    private final ServiceConfigRef<KmsConfig> kmsConfig = registerServiceConfig(KmsConfig.builder().build());
    private final ServiceConfigRef<VaultConfig> vaultConfig = registerServiceConfig(VaultConfig.builder().build());
    private final ServiceConfigRef<StreamingConfig> streamingConfig = registerServiceConfig(StreamingConfig.builder().build());
    private final ServiceConfigRef<FunctionsConfig> functionsConfig = registerServiceConfig(FunctionsConfig.builder().build());
    private final ServiceConfigRef<OkeConfig> okeConfig = registerServiceConfig(OkeConfig.builder().build());
    private final ServiceConfigRef<OrganizationsConfig> organizationsConfig = registerServiceConfig(OrganizationsConfig.builder().build());
    private final ServiceConfigRef<GovernanceRulesConfig> governanceRulesConfig = registerServiceConfig(GovernanceRulesConfig.builder().build());
    private final ServiceConfigRef<PsqlConfig> psqlConfig = registerServiceConfig(PsqlConfig.builder().build());
    private final ServiceConfigRef<MysqlConfig> mysqlConfig = registerServiceConfig(MysqlConfig.builder().build());
    private final ServiceConfigRef<DatabaseConfig> databaseConfig = registerServiceConfig(DatabaseConfig.builder().build());
    private final ServiceConfigRef<RedisConfig> redisConfig = registerServiceConfig(RedisConfig.builder().build());
    private final ServiceConfigRef<EventsConfig> eventsConfig = registerServiceConfig(EventsConfig.builder().build());
    private final ServiceConfigRef<NotificationsConfig> notificationsConfig = registerServiceConfig(NotificationsConfig.builder().build());
    private final ServiceConfigRef<MonitoringConfig> monitoringConfig = registerServiceConfig(MonitoringConfig.builder().build());
    private final ServiceConfigRef<LoggingConfig> loggingConfig = registerServiceConfig(LoggingConfig.builder().build());
    private final ServiceConfigRef<NosqlConfig> nosqlConfig = registerServiceConfig(NosqlConfig.builder().build());
    private final ServiceConfigRef<DnsConfig> dnsConfig = registerServiceConfig(DnsConfig.builder().build());
    private final ServiceConfigRef<NetworkingConfig> networkingConfig = registerServiceConfig(NetworkingConfig.builder().build());
    private final ServiceConfigRef<ArtifactsConfig> artifactsConfig = registerServiceConfig(ArtifactsConfig.builder().build());
    private final ServiceConfigRef<ContainerInstancesConfig> containerInstancesConfig = registerServiceConfig(ContainerInstancesConfig.builder().build());
    private final ServiceConfigRef<ApiGatewayConfig> apiGatewayConfig = registerServiceConfig(ApiGatewayConfig.builder().build());
    private final ServiceConfigRef<LoadBalancerConfig> loadBalancerConfig = registerServiceConfig(LoadBalancerConfig.builder().build());

    /**
     * Creates a new Floci OCI container with the default image ({@code floci/floci-oci:latest}).
     */
    public FlociOciContainer() {
        this(DEFAULT_IMAGE_NAME.withTag(DEFAULT_TAG));
    }

    /**
     * Creates a new Floci OCI container with the specified image name.
     *
     * @param dockerImageName the Docker image name (must be compatible with {@code floci/floci-oci})
     */
    public FlociOciContainer(String dockerImageName) {
        this(DockerImageName.parse(dockerImageName));
    }

    /**
     * Creates a new Floci OCI container with the specified Docker image name.
     *
     * @param dockerImageName the Docker image name (must be compatible with {@code floci/floci-oci})
     */
    public FlociOciContainer(DockerImageName dockerImageName) {
        super(dockerImageName, DESCRIPTOR);

        // In addition to the health check, wait for the startup hooks:
        // /_floci/init reports "ready": true once all startup hooks have completed. While signatures are
        // required (AuthConfig#requireSignature), older Floci OCI images also reject unsigned requests to their own
        // control-plane endpoints with 401 NotAuthenticated, which is then the best readiness signal available.
        waitingFor(controlPlaneWaitStrategy(ControlPlane.Readiness.init(response ->
                        INIT_READINESS.isReady(response)
                                || (response.statusCode() == 401 && response.body().contains(NOT_AUTHENTICATED_CODE))))
                .withStartupTimeout(Duration.ofSeconds(60)));

        withRegion(DEFAULT_REGION);
        withRealm(DEFAULT_REALM);
        withTenancyId(DEFAULT_TENANCY_ID);
        withNamespace(DEFAULT_NAMESPACE);

        applyAllConfigs();
    }

    @Override
    protected void applyGlobalEnvVars() {
        tlsConfig.applyEnvVarsToContainer(this);
        applyAuthConfig();
    }

    @Override
    public FlociOciContainer withEnv(String key, String value) {
        super.withEnv(key, value);
        recordExplicitAuthEnv(key, value);
        return this;
    }

    @Override
    public FlociOciContainer withEnv(Map<String, String> env) {
        super.withEnv(env);
        env.forEach(this::recordExplicitAuthEnv);
        return this;
    }

    @Override
    public Map<String, String> getEnvMap() {
        Map<String, String> env = super.getEnvMap();
        // GenericContainer can call this override before this class's fields are initialized.
        return explicitAuthEnv == null ? env : new TrackedEnvironment(env, this::recordExplicitAuthEnv);
    }

    private void recordExplicitAuthEnv(String key, String value) {
        if (!applyingAuthConfig && explicitAuthEnv != null && AUTH_ENV_KEYS.contains(key)) {
            // A null marker records an explicit removal, including map-view edits.
            explicitAuthEnv.put(key, value);
        }
    }

    private void applyAuthConfig() {
        applyingAuthConfig = true;
        try {
            if (authConfig.getTrustedPublicKeys().isEmpty()) {
                super.getEnvMap().remove(TRUSTED_KEYS_ENV);
            }
            authConfig.applyEnvVarsToContainer(this);
            explicitAuthEnv.forEach((key, value) -> {
                if (value == null) {
                    super.getEnvMap().remove(key);
                } else {
                    super.withEnv(key, value);
                }
            });
        } finally {
            applyingAuthConfig = false;
        }
    }

    /** A backed map view which records caller writes even when the value is unchanged. */
    private static final class TrackedEnvironment extends AbstractMap<String, String> {
        private final Map<String, String> env;
        private final BiConsumer<String, String> written;

        private TrackedEnvironment(Map<String, String> env, BiConsumer<String, String> written) {
            this.env = env;
            this.written = written;
        }

        @Override
        public String get(Object key) {
            return env.get(key);
        }

        @Override
        public boolean containsKey(Object key) {
            return env.containsKey(key);
        }

        @Override
        public int size() {
            return env.size();
        }

        @Override
        public String put(String key, String value) {
            String previous = env.put(key, value);
            written.accept(key, value);
            return previous;
        }

        @Override
        public String remove(Object key) {
            boolean present = env.containsKey(key);
            String previous = env.remove(key);
            if (present && key instanceof String name) {
                written.accept(name, null);
            }
            return previous;
        }

        @Override
        public Set<Entry<String, String>> entrySet() {
            return new AbstractSet<>() {
                @Override
                public int size() {
                    return env.size();
                }

                @Override
                public Iterator<Entry<String, String>> iterator() {
                    Iterator<Entry<String, String>> entries = env.entrySet().iterator();
                    return new Iterator<>() {
                        private Entry<String, String> current;

                        @Override
                        public boolean hasNext() {
                            return entries.hasNext();
                        }

                        @Override
                        public Entry<String, String> next() {
                            current = entries.next();
                            Entry<String, String> entry = current;
                            return new Entry<>() {
                                @Override
                                public String getKey() {
                                    return entry.getKey();
                                }

                                @Override
                                public String getValue() {
                                    return entry.getValue();
                                }

                                @Override
                                public String setValue(String value) {
                                    String previous = entry.setValue(value);
                                    written.accept(entry.getKey(), value);
                                    return previous;
                                }

                                @Override
                                public boolean equals(Object other) {
                                    return other instanceof Entry<?, ?> that
                                            && Objects.equals(getKey(), that.getKey())
                                            && Objects.equals(getValue(), that.getValue());
                                }

                                @Override
                                public int hashCode() {
                                    return Objects.hashCode(getKey()) ^ Objects.hashCode(getValue());
                                }
                            };
                        }

                        @Override
                        public void remove() {
                            entries.remove();
                            written.accept(current.getKey(), null);
                        }
                    };
                }
            };
        }
    }

    /**
     * Returns the endpoint URL for connecting to Floci OCI (e.g. {@code http://localhost:32781}). While TLS is
     * enabled via {@link #withTlsConfig(Consumer)}, this is an {@code https://} URL, matching the URLs Floci OCI
     * returns in API responses; clients then have to trust the certificate returned by
     * {@link #getTlsCertificate()}. Plain HTTP keeps working on the same port.
     *
     * @return the endpoint URL
     */
    @Override
    public String getEndpoint() {
        return String.format("%s://%s:%d", tlsConfig.isEnabled() ? "https" : "http", getHost(), getMappedPort(PORT));
    }

    /**
     * Fetches the PEM-encoded certificate Floci OCI serves HTTPS with (either the one configured via
     * {@link TlsConfig.Builder#certPath(String)}, or the auto-generated self-signed one) from
     * {@code GET /_floci/tls-cert}. Images before 0.7.0 have no such endpoint; there the certificate file is copied
     * out of the container instead. Import it into the trust store of HTTPS clients.
     *
     * <p>TLS counts as enabled when the container's environment sets {@code FLOCI_OCI_TLS_ENABLED=true}, which
     * {@link #withTlsConfig(Consumer)} does; setting it via {@link #withEnv(String, String)} works too.
     *
     * @return the PEM-encoded TLS certificate
     * @throws IllegalStateException if TLS is not enabled
     */
    public String getTlsCertificate() {
        if (!isTlsEnabled()) {
            throw new IllegalStateException("TLS is not enabled, see withTlsConfig(...)");
        }

        return getControlPlane().tlsCertificate().orElseGet(() -> {
            String certPath = getEnvMap().getOrDefault("FLOCI_OCI_TLS_CERT_PATH", SELF_SIGNED_CERT_PATH);
            return copyFileFromContainer(certPath, in -> new String(in.readAllBytes(), StandardCharsets.UTF_8));
        });
    }

    /**
     * Returns the TLS configuration.
     *
     * @return the TLS configuration
     */
    public TlsConfig getTlsConfig() {
        return tlsConfig;
    }

    /**
     * Configures TLS/HTTPS for the Floci OCI server. When enabled, HTTP and HTTPS are served on the same port;
     * {@link #getEndpoint()} returns an {@code https://} URL and HTTPS clients have to trust
     * {@link #getTlsCertificate()}.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withTlsConfig(c -> c.enabled(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link TlsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withTlsConfig(Consumer<TlsConfig.Builder> configurer) {
        TlsConfig.Builder builder = tlsConfig.toBuilder();
        configurer.accept(builder);
        this.tlsConfig = builder.build();
        tlsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Returns the default region of Floci OCI (default {@value DEFAULT_REGION}), e.g. for the {@code region(...)}
     * of OCI SDK client builders.
     *
     * @return the region identifier
     */
    public String getRegion() {
        return getEnvMap().get(REGION_ENV_VAR);
    }

    /**
     * Sets the default region of Floci OCI, used for region-scoped OCIDs and in URLs Floci OCI returns.
     *
     * @param region the region identifier (default {@value DEFAULT_REGION})
     * @return this container instance
     */
    public FlociOciContainer withRegion(String region) {
        return withEnv(REGION_ENV_VAR, region);
    }

    /**
     * Returns the OCI realm key Floci OCI uses when minting OCIDs (default {@value DEFAULT_REALM}).
     *
     * @return the realm key
     */
    public String getRealm() {
        return getEnvMap().get(REALM_ENV_VAR);
    }

    /**
     * Sets the OCI realm key Floci OCI uses when minting OCIDs ({@code oc1} is the commercial realm).
     *
     * @param realm the realm key (default {@value DEFAULT_REALM})
     * @return this container instance
     */
    public FlociOciContainer withRealm(String realm) {
        return withEnv(REALM_ENV_VAR, realm);
    }

    /**
     * Returns the OCID of the default tenancy. Floci OCI uses it for requests that carry no parseable
     * {@code Authorization} signature; signed requests use the tenancy of their signing key instead.
     *
     * @return the tenancy OCID
     */
    public String getTenancyId() {
        return getEnvMap().get(TENANCY_ID_ENV_VAR);
    }

    /**
     * Sets the OCID of the default tenancy, used for requests that carry no parseable {@code Authorization}
     * signature.
     *
     * @param tenancyId the tenancy OCID (default {@value DEFAULT_TENANCY_ID})
     * @return this container instance
     */
    public FlociOciContainer withTenancyId(String tenancyId) {
        return withEnv(TENANCY_ID_ENV_VAR, tenancyId);
    }

    /**
     * Returns the Object Storage namespace of the emulated tenancy (default {@value DEFAULT_NAMESPACE}).
     *
     * @return the Object Storage namespace
     */
    public String getNamespace() {
        return getEnvMap().get(NAMESPACE_ENV_VAR);
    }

    /**
     * Sets the Object Storage namespace of the emulated tenancy, as returned by {@code GetNamespace}. Floci OCI
     * accepts any namespace on read.
     *
     * @param namespace the Object Storage namespace (default {@value DEFAULT_NAMESPACE})
     * @return this container instance
     */
    public FlociOciContainer withNamespace(String namespace) {
        return withEnv(NAMESPACE_ENV_VAR, namespace);
    }

    /**
     * Returns an OCI configuration file profile (user, tenancy, fingerprint, key file, region) for signing requests
     * to this container, which the OCI SDKs' file-based authentication can load (see {@link OciConfigProfile}).
     *
     * <p>By default Floci OCI parses, but does not verify, request signatures, so the profile signs with a throwaway
     * RSA key that is generated once per container and stored in a temporary PEM file deleted when the JVM exits.
     * With signature verification turned on, copy {@link OciConfigProfile#getKeyFile()} into the container and list
     * it in {@link AuthConfig.Builder#trustedPublicKeys(java.util.List)}, so its signatures verify. The tenancy and
     * region are the container's current {@link #getTenancyId()} and {@link #getRegion()}. The container does not
     * have to be running.
     *
     * @return the configuration profile
     * @throws UncheckedIOException  if the key file cannot be written
     * @throws IllegalStateException if no RSA key can be generated
     */
    public synchronized OciConfigProfile getConfigProfile() {
        if (signingKeyFile == null) {
            KeyPair keyPair = generateSigningKey();
            signingKeyFingerprint = fingerprint(keyPair);
            signingKeyFile = writePrivateKey(keyPair);
        }
        return new OciConfigProfile(OciConfigProfile.DEFAULT_PROFILE_NAME, CONFIG_PROFILE_USER_ID,
                signingKeyFingerprint, getTenancyId(), getRegion(), signingKeyFile);
    }

    private static KeyPair generateSigningKey() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(SIGNING_KEY_SIZE);
            return generator.generateKeyPair();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Failed to generate an RSA key for signing OCI requests", e);
        }
    }

    /**
     * Returns the OCI API key fingerprint: the MD5 digest of the DER-encoded public key as colon-separated hex.
     */
    private static String fingerprint(KeyPair keyPair) {
        try {
            byte[] digest = MessageDigest.getInstance("MD5").digest(keyPair.getPublic().getEncoded());
            StringJoiner fingerprint = new StringJoiner(":");
            for (byte b : digest) {
                fingerprint.add(String.format("%02x", b));
            }
            return fingerprint.toString();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Failed to compute the fingerprint of the OCI signing key", e);
        }
    }

    private static Path writePrivateKey(KeyPair keyPair) {
        String pem = "-----BEGIN PRIVATE KEY-----\n"
                + Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.US_ASCII))
                .encodeToString(keyPair.getPrivate().getEncoded())
                + "\n-----END PRIVATE KEY-----\n";
        try {
            Path file = Files.createTempFile("floci-oci-key-", ".pem");
            file.toFile().deleteOnExit();
            return Files.writeString(file, pem, StandardCharsets.US_ASCII);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write the OCI signing key", e);
        }
    }

    /**
     * Returns the authentication configuration.
     *
     * @return the authentication configuration
     */
    public AuthConfig getAuthConfig() {
        return authConfig;
    }

    /**
     * Configures authentication of the Floci OCI server, e.g. to reject unsigned requests.
     * Explicit authentication environment entries set with {@link #withEnv(String, String)} or
     * {@link #getEnvMap()} take precedence across configuration updates. Clearing a typed trusted-key list
     * removes its generated variable while preserving explicit caller entries.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withAuthConfig(c -> c.requireSignature(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link AuthConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withAuthConfig(Consumer<AuthConfig.Builder> configurer) {
        AuthConfig.Builder builder = authConfig.toBuilder();
        configurer.accept(builder);
        this.authConfig = builder.build();
        applyAuthConfig();
        return this;
    }

    /**
     * Returns the OCI Identity and Access Management configuration.
     *
     * @return the OCI Identity and Access Management configuration
     */
    public IdentityConfig getIdentityConfig() {
        return identityConfig.get();
    }

    /**
     * Configures OCI Identity and Access Management.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withIdentityConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link IdentityConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withIdentityConfig(Consumer<IdentityConfig.Builder> configurer) {
        return updateServiceConfig(identityConfig, configurer);
    }

    /**
     * Returns the OCI Object Storage configuration.
     *
     * @return the OCI Object Storage configuration
     */
    public ObjectStorageConfig getObjectStorageConfig() {
        return objectStorageConfig.get();
    }

    /**
     * Configures OCI Object Storage.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withObjectStorageConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ObjectStorageConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withObjectStorageConfig(Consumer<ObjectStorageConfig.Builder> configurer) {
        return updateServiceConfig(objectStorageConfig, configurer);
    }

    /**
     * Returns the OCI Queue configuration.
     *
     * @return the OCI Queue configuration
     */
    public QueueConfig getQueueConfig() {
        return queueConfig.get();
    }

    /**
     * Configures OCI Queue.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withQueueConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link QueueConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withQueueConfig(Consumer<QueueConfig.Builder> configurer) {
        return updateServiceConfig(queueConfig, configurer);
    }

    /**
     * Returns the OCI Key Management configuration.
     *
     * @return the OCI Key Management configuration
     */
    public KmsConfig getKmsConfig() {
        return kmsConfig.get();
    }

    /**
     * Configures OCI Key Management.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withKmsConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link KmsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withKmsConfig(Consumer<KmsConfig.Builder> configurer) {
        return updateServiceConfig(kmsConfig, configurer);
    }

    /**
     * Returns the OCI Vault secrets configuration.
     *
     * @return the OCI Vault secrets configuration
     */
    public VaultConfig getVaultConfig() {
        return vaultConfig.get();
    }

    /**
     * Configures OCI Vault secrets.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withVaultConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link VaultConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withVaultConfig(Consumer<VaultConfig.Builder> configurer) {
        return updateServiceConfig(vaultConfig, configurer);
    }

    /**
     * Returns the OCI Streaming configuration.
     *
     * @return the OCI Streaming configuration
     */
    public StreamingConfig getStreamingConfig() {
        return streamingConfig.get();
    }

    /**
     * Configures OCI Streaming, which runs a Redpanda broker per stream pool in a sibling container and therefore
     * requires the Docker socket unless mocked.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withStreamingConfig(c -> c.mock(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link StreamingConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withStreamingConfig(Consumer<StreamingConfig.Builder> configurer) {
        return updateServiceConfig(streamingConfig, configurer);
    }

    /**
     * Returns the OCI Functions configuration.
     *
     * @return the OCI Functions configuration
     */
    public FunctionsConfig getFunctionsConfig() {
        return functionsConfig.get();
    }

    /**
     * Configures OCI Functions, which runs invocations in a sibling Fn server container and therefore requires
     * the Docker socket unless mocked.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withFunctionsConfig(c -> c.mock(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link FunctionsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withFunctionsConfig(Consumer<FunctionsConfig.Builder> configurer) {
        return updateServiceConfig(functionsConfig, configurer);
    }

    /**
     * Returns the Oracle Container Engine for Kubernetes (OKE) configuration.
     *
     * @return the Oracle Container Engine for Kubernetes (OKE) configuration
     */
    public OkeConfig getOkeConfig() {
        return okeConfig.get();
    }

    /**
     * Configures Oracle Container Engine for Kubernetes (OKE), which runs clusters in sibling k3s containers and
     * therefore requires the Docker socket unless mocked.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withOkeConfig(c -> c.mock(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link OkeConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withOkeConfig(Consumer<OkeConfig.Builder> configurer) {
        return updateServiceConfig(okeConfig, configurer);
    }

    /**
     * Returns the OCI Organizations configuration.
     *
     * @return the OCI Organizations configuration
     */
    public OrganizationsConfig getOrganizationsConfig() {
        return organizationsConfig.get();
    }

    /**
     * Configures OCI Organizations (Tenant Manager control plane): organizations, child tenancies and their links.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withOrganizationsConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link OrganizationsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withOrganizationsConfig(Consumer<OrganizationsConfig.Builder> configurer) {
        return updateServiceConfig(organizationsConfig, configurer);
    }

    /**
     * Returns the OCI Governance Rules configuration.
     *
     * @return the OCI Governance Rules configuration
     */
    public GovernanceRulesConfig getGovernanceRulesConfig() {
        return governanceRulesConfig.get();
    }

    /**
     * Configures OCI Governance Rules: rules a parent tenancy defines for the child tenancies of its organization.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withGovernanceRulesConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link GovernanceRulesConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withGovernanceRulesConfig(Consumer<GovernanceRulesConfig.Builder> configurer) {
        return updateServiceConfig(governanceRulesConfig, configurer);
    }

    /**
     * Returns the OCI Database with PostgreSQL configuration.
     *
     * @return the OCI Database with PostgreSQL configuration
     */
    public PsqlConfig getPsqlConfig() {
        return psqlConfig.get();
    }

    /**
     * Configures OCI Database with PostgreSQL, which runs each DB system in a sibling PostgreSQL container and therefore requires the Docker socket unless mocked.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withPsqlConfig(c -> c.mock(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link PsqlConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withPsqlConfig(Consumer<PsqlConfig.Builder> configurer) {
        return updateServiceConfig(psqlConfig, configurer);
    }

    /**
     * Returns the OCI MySQL HeatWave configuration.
     *
     * @return the OCI MySQL HeatWave configuration
     */
    public MysqlConfig getMysqlConfig() {
        return mysqlConfig.get();
    }

    /**
     * Configures OCI MySQL HeatWave, which runs each DB system in a sibling MySQL container and therefore requires
     * the Docker socket unless mocked.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withMysqlConfig(c -> c.mock(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link MysqlConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withMysqlConfig(Consumer<MysqlConfig.Builder> configurer) {
        return updateServiceConfig(mysqlConfig, configurer);
    }

    /**
     * Returns the OCI Autonomous Database configuration.
     *
     * @return the OCI Autonomous Database configuration
     */
    public DatabaseConfig getDatabaseConfig() {
        return databaseConfig.get();
    }

    /**
     * Configures OCI Autonomous Database, which runs each database in a sibling Autonomous Database Free container
     * (an image of about 12 GB) and therefore requires the Docker socket unless mocked.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withDatabaseConfig(c -> c.mock(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link DatabaseConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withDatabaseConfig(Consumer<DatabaseConfig.Builder> configurer) {
        return updateServiceConfig(databaseConfig, configurer);
    }

    /**
     * Returns the OCI Cache configuration.
     *
     * @return the OCI Cache configuration
     */
    public RedisConfig getRedisConfig() {
        return redisConfig.get();
    }

    /**
     * Configures OCI Cache (Redis and Valkey), which runs each cluster in a sibling Valkey or Redis container and
     * therefore requires the Docker socket unless mocked.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withRedisConfig(c -> c.mock(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link RedisConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withRedisConfig(Consumer<RedisConfig.Builder> configurer) {
        return updateServiceConfig(redisConfig, configurer);
    }

    /**
     * Returns the OCI Events configuration.
     *
     * @return the OCI Events configuration
     */
    public EventsConfig getEventsConfig() {
        return eventsConfig.get();
    }

    /**
     * Configures OCI Events.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withEventsConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link EventsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withEventsConfig(Consumer<EventsConfig.Builder> configurer) {
        return updateServiceConfig(eventsConfig, configurer);
    }

    /**
     * Returns the OCI Notifications configuration.
     *
     * @return the OCI Notifications configuration
     */
    public NotificationsConfig getNotificationsConfig() {
        return notificationsConfig.get();
    }

    /**
     * Configures OCI Notifications.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withNotificationsConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link NotificationsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withNotificationsConfig(Consumer<NotificationsConfig.Builder> configurer) {
        return updateServiceConfig(notificationsConfig, configurer);
    }

    /**
     * Returns the OCI Monitoring configuration.
     *
     * @return the OCI Monitoring configuration
     */
    public MonitoringConfig getMonitoringConfig() {
        return monitoringConfig.get();
    }

    /**
     * Configures OCI Monitoring.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withMonitoringConfig(c -> c.alarmEvaluationIntervalSeconds(5));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link MonitoringConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withMonitoringConfig(Consumer<MonitoringConfig.Builder> configurer) {
        return updateServiceConfig(monitoringConfig, configurer);
    }

    /**
     * Returns the OCI Logging configuration.
     *
     * @return the OCI Logging configuration
     */
    public LoggingConfig getLoggingConfig() {
        return loggingConfig.get();
    }

    /**
     * Configures OCI Logging (management, ingestion and search).
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withLoggingConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link LoggingConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withLoggingConfig(Consumer<LoggingConfig.Builder> configurer) {
        return updateServiceConfig(loggingConfig, configurer);
    }

    /**
     * Returns the OCI NoSQL Database configuration.
     *
     * @return the OCI NoSQL Database configuration
     */
    public NosqlConfig getNosqlConfig() {
        return nosqlConfig.get();
    }

    /**
     * Configures OCI NoSQL Database.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withNosqlConfig(c -> c.ttlSweepIntervalSeconds(5));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link NosqlConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withNosqlConfig(Consumer<NosqlConfig.Builder> configurer) {
        return updateServiceConfig(nosqlConfig, configurer);
    }

    /**
     * Returns the OCI DNS configuration.
     *
     * @return the OCI DNS configuration
     */
    public DnsConfig getDnsConfig() {
        return dnsConfig.get();
    }

    /**
     * Configures OCI DNS (zones, records, views and resolvers).
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withDnsConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link DnsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withDnsConfig(Consumer<DnsConfig.Builder> configurer) {
        return updateServiceConfig(dnsConfig, configurer);
    }

    /**
     * Returns the OCI Networking configuration.
     *
     * @return the OCI Networking configuration
     */
    public NetworkingConfig getNetworkingConfig() {
        return networkingConfig.get();
    }

    /**
     * Configures OCI Networking (Core VCNs, subnets, gateways, route tables, security lists, NSGs and DHCP
     * options). OKE, Functions, the database services and others reject VCN and subnet OCIDs that do not exist, so
     * keep it enabled while using them.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withNetworkingConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link NetworkingConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withNetworkingConfig(Consumer<NetworkingConfig.Builder> configurer) {
        return updateServiceConfig(networkingConfig, configurer);
    }

    /**
     * Returns the OCI Container Registry configuration.
     *
     * @return the OCI Container Registry configuration
     */
    public ArtifactsConfig getArtifactsConfig() {
        return artifactsConfig.get();
    }

    /**
     * Configures OCI Container Registry (OCIR), whose data plane is backed by a sibling registry container and
     * therefore requires the Docker socket unless mocked.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withArtifactsConfig(c -> c.mock(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ArtifactsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withArtifactsConfig(Consumer<ArtifactsConfig.Builder> configurer) {
        return updateServiceConfig(artifactsConfig, configurer);
    }

    /**
     * Returns the OCI Container Instances configuration.
     *
     * @return the OCI Container Instances configuration
     */
    public ContainerInstancesConfig getContainerInstancesConfig() {
        return containerInstancesConfig.get();
    }

    /**
     * Configures OCI Container Instances, which runs each container instance's containers as sibling containers and
     * therefore requires the Docker socket unless mocked.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withContainerInstancesConfig(c -> c.mock(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ContainerInstancesConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withContainerInstancesConfig(Consumer<ContainerInstancesConfig.Builder> configurer) {
        return updateServiceConfig(containerInstancesConfig, configurer);
    }

    /**
     * Returns the OCI API Gateway configuration.
     *
     * @return the OCI API Gateway configuration
     */
    public ApiGatewayConfig getApiGatewayConfig() {
        return apiGatewayConfig.get();
    }

    /**
     * Configures OCI API Gateway.
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withApiGatewayConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ApiGatewayConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withApiGatewayConfig(Consumer<ApiGatewayConfig.Builder> configurer) {
        return updateServiceConfig(apiGatewayConfig, configurer);
    }

    /**
     * Returns the OCI Load Balancer configuration.
     *
     * @return the OCI Load Balancer configuration
     */
    public LoadBalancerConfig getLoadBalancerConfig() {
        return loadBalancerConfig.get();
    }

    /**
     * Configures OCI Load Balancer (management plane only).
     *
     * <pre>{@code
     * new FlociOciContainer()
     *     .withLoadBalancerConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link LoadBalancerConfig.Builder} to modify
     * @return this container instance
     */
    public FlociOciContainer withLoadBalancerConfig(Consumer<LoadBalancerConfig.Builder> configurer) {
        return updateServiceConfig(loadBalancerConfig, configurer);
    }
}
