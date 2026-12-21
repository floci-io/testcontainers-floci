package io.floci.testcontainers.oci;

import com.oracle.bmc.auth.BasicAuthenticationDetailsProvider;
import com.oracle.bmc.auth.ConfigFileAuthenticationDetailsProvider;
import com.oracle.bmc.http.signing.DefaultRequestSigner;
import com.oracle.bmc.http.signing.RequestSigner;
import com.oracle.bmc.model.BmcException;
import com.oracle.bmc.objectstorage.ObjectStorageClient;
import com.oracle.bmc.objectstorage.requests.GetNamespaceRequest;
import io.floci.testcontainers.core.testing.TestImages;
import io.floci.testcontainers.oci.config.AuthConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testcontainers.utility.MountableFile;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("integration")
class FlociOciContainerAuthTest {

    private static final String IMAGE = TestImages.pinnedImage(FlociOciContainer.DESCRIPTOR);

    private static final String TRUSTED_KEY = "/tmp/trusted-key.pem";

    private static FlociOciContainer floci;

    @BeforeAll
    static void startContainer() {
        floci = new FlociOciContainer(IMAGE)
                .withAuthConfig(c -> c.requireSignature(true));
        floci.start();
    }

    @AfterAll
    static void stopContainer() {
        floci.stop();
    }

    @Test
    void shouldAcceptSignedRequest() throws Exception {
        HttpResponse<String> response = sendSigned(floci, TestAuthenticationProviders.forContainer(floci));

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains(floci.getNamespace());
    }

    @Test
    void shouldVerifySignaturesAgainstTrustedKeysInStrictMode() throws Exception {
        try (FlociOciContainer strict = new FlociOciContainer(IMAGE)) {
            // the key of getConfigProfile() is generated before the start, so it can be trusted up front
            OciConfigProfile profile = strict.getConfigProfile();
            strict.withCopyFileToContainer(MountableFile.forHostPath(profile.getKeyFile(), 0644), TRUSTED_KEY)
                    .withAuthConfig(c -> c
                            .requireSignature(true)
                            .signatureVerification(AuthConfig.SignatureVerification.STRICT)
                            .trustedPublicKeys(List.of(TRUSTED_KEY)));
            strict.start();

            BasicAuthenticationDetailsProvider trusted = new ConfigFileAuthenticationDetailsProvider(
                    profile.writeConfigFile().toString(), profile.getName());

            assertThat(getNamespace(strict, trusted)).isEqualTo(strict.getNamespace());
            assertThat(send(HttpRequest.newBuilder(namespaceUri(strict)).build()).statusCode()).isEqualTo(401);
            assertThatThrownBy(() -> getNamespace(strict, TestAuthenticationProviders.forContainer(strict)))
                    .isInstanceOfSatisfying(BmcException.class, e -> assertThat(e.getStatusCode()).isEqualTo(401));
        }
    }

    @Test
    void shouldRejectUnsignedRequest() throws Exception {
        HttpResponse<String> response = send(HttpRequest.newBuilder(namespaceUri()).build());

        assertThat(response.statusCode()).isEqualTo(401);
    }

    private static URI namespaceUri() {
        return namespaceUri(floci);
    }

    private static URI namespaceUri(FlociOciContainer container) {
        return URI.create(container.getEndpoint() + "/n/");
    }

    private static String getNamespace(FlociOciContainer container, BasicAuthenticationDetailsProvider auth) {
        ObjectStorageClient.Builder builder = ObjectStorageClient.builder();
        builder.endpoint(container.getEndpoint());
        try (ObjectStorageClient objectStorage = builder.build(auth)) {
            return objectStorage.getNamespace(GetNamespaceRequest.builder().build()).getValue();
        }
    }

    private static HttpResponse<String> sendSigned(FlociOciContainer container,
                                                   BasicAuthenticationDetailsProvider auth) throws Exception {
        URI uri = namespaceUri(container);
        RequestSigner signer = DefaultRequestSigner.createRequestSigner(auth);
        Map<String, String> signedHeaders = signer.signRequest(uri, "GET", new HashMap<>(), null);

        HttpRequest.Builder request = HttpRequest.newBuilder(uri);
        // the host header is set by the HTTP client itself (and restricted), but it is part of the signature
        signedHeaders.forEach((name, value) -> {
            if (!"host".equalsIgnoreCase(name)) {
                request.header(name, value);
            }
        });
        return send(request.build());
    }

    private static HttpResponse<String> send(HttpRequest request) throws Exception {
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }
}
