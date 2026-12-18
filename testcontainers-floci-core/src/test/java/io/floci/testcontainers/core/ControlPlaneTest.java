package io.floci.testcontainers.core;

import com.sun.net.httpserver.HttpServer;
import io.floci.testcontainers.core.ControlPlane.Mode;
import io.floci.testcontainers.core.ControlPlane.Readiness;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests the detection of pre-contract images and the legacy fallback of {@link ControlPlane} against a stub HTTP
 * server that answers like a contract or a pre-contract Floci image.
 */
class ControlPlaneTest {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final Duration POLL_INTERVAL = Duration.ofMillis(10);
    private static final String PEM = "-----BEGIN CERTIFICATE-----\nMIIB\n-----END CERTIFICATE-----\n";

    /** Like Floci GCP: every legacy path differs from the contract, so health decides. */
    private static final CloudDescriptor GCP = descriptor("gcp", 4588, ControlPlanePaths.builder()
            .health("/_floci-gcp/health")
            .init("/_floci-gcp/init")
            .reset("/_floci-gcp/state/reset")
            .tlsCert("/_floci-gcp/tls-cert")
            .build());

    /** Like Floci Azure: the same health path either way, a different legacy reset, no legacy init. */
    private static final CloudDescriptor AZ = descriptor("az", 4577, ControlPlanePaths.builder()
            .health("/_floci/health")
            .reset("/_admin/reset")
            .tlsCert("/_floci/tls-cert")
            .build());

    /** Like Floci OCI: no legacy TLS certificate endpoint. */
    private static final CloudDescriptor OCI = descriptor("oci", 4599, ControlPlanePaths.builder()
            .health("/_floci-oci/health")
            .init("/_floci-oci/init")
            .reset("/_floci-oci/state/reset")
            .build());

    private static final CloudDescriptor AWS = descriptor("aws", 4566, ControlPlanePaths.builder()
            .health("/_floci/health")
            .init("/_floci/init")
            .reset("/_floci/state/reset")
            .tlsCert("/_floci/ca.pem")
            .build());

    private StubServer server;

    @BeforeEach
    void startServer() throws IOException {
        server = new StubServer();
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    void shouldSendNoLegacyRequestToContractImage() {
        server.answer("GET /_floci/health", 200, "{\"status\":\"UP\",\"cloud\":\"gcp\"}");
        server.answer("POST /_floci/state/reset", 200, "{\"status\":\"OK\"}");
        server.answer("GET /_floci/tls-cert", 200, PEM);
        ControlPlane controlPlane = controlPlane(GCP);

        controlPlane.awaitReady(Readiness.health(), TIMEOUT);
        controlPlane.reset();

        assertThat(controlPlane.tlsCertificate()).contains(PEM);
        assertThat(controlPlane.getMode()).isEqualTo(Mode.CONTRACT);
        assertThat(server.requests())
                .containsExactly("GET /_floci/health", "POST /_floci/state/reset", "GET /_floci/tls-cert");
    }

    @Test
    void shouldSwitchToLegacyPathsOn404AndStayThere() {
        // An older Floci GCP answers /_floci/* with a GCS "bucket not found" 404, which must not be inspected
        server.answer("GET /_floci/health", 404, "{\"error\":{\"code\":404,\"message\":\"bucket not found\"}}");
        server.answer("GET /_floci-gcp/health", 200, "{\"status\":\"UP\"}");
        server.answer("POST /_floci-gcp/state/reset", 200, "{\"status\":\"OK\"}");
        server.answer("GET /_floci-gcp/tls-cert", 200, PEM);
        ControlPlane controlPlane = controlPlane(GCP);

        controlPlane.awaitReady(Readiness.health(), TIMEOUT);
        controlPlane.reset();
        controlPlane.reset();

        assertThat(controlPlane.tlsCertificate()).contains(PEM);
        assertThat(controlPlane.getMode()).isEqualTo(Mode.LEGACY);
        assertThat(server.requests()).containsExactly(
                "GET /_floci/health",
                "GET /_floci-gcp/health",
                "POST /_floci-gcp/state/reset",
                "POST /_floci-gcp/state/reset",
                "GET /_floci-gcp/tls-cert");
    }

    @Test
    void shouldKeepWaitingWhileLegacyHealthAnswers404() {
        server.answer("GET /_floci/health", 404, "");
        server.answerInTurn("GET /_floci-gcp/health", 404, "", 404, "", 200, "{\"status\":\"UP\"}");
        ControlPlane controlPlane = controlPlane(GCP);

        controlPlane.awaitReady(Readiness.health(), TIMEOUT);

        assertThat(controlPlane.getMode()).isEqualTo(Mode.LEGACY);
        assertThat(server.requests()).containsExactly(
                "GET /_floci/health", "GET /_floci-gcp/health", "GET /_floci-gcp/health", "GET /_floci-gcp/health");
    }

    @Test
    void shouldWaitOnLegacyInitAfterSwitching() {
        server.answer("GET /_floci/health", 404, "");
        server.answer("GET /_floci-oci/health", 200, "{\"status\":\"UP\"}");
        server.answerInTurn("GET /_floci-oci/init", 200, "{\"completed\":{\"ready\":false}}",
                200, "{\"completed\":{\"ready\":true}}");
        ControlPlane controlPlane = controlPlane(OCI);

        controlPlane.awaitReady(Readiness.initReady(), TIMEOUT);

        assertThat(controlPlane.getMode()).isEqualTo(Mode.LEGACY);
        assertThat(server.requests())
                .containsExactly("GET /_floci/health", "GET /_floci-oci/health",
                        "GET /_floci-oci/init", "GET /_floci-oci/init");
    }

    @Test
    void shouldTreatSignatureEnforcementAsContract() {
        server.answer("GET /_floci/health", 401, "{\"code\":\"NotAuthenticated\"}");
        server.answer("GET /_floci/init", 200, "{\"completed\":{\"ready\":true}}");
        ControlPlane controlPlane = controlPlane(OCI);

        controlPlane.awaitReady(Readiness.init(Readiness.initReady()::isReady), TIMEOUT);

        assertThat(controlPlane.getMode()).isEqualTo(Mode.CONTRACT);
        assertThat(server.requests()).containsExactly("GET /_floci/health", "GET /_floci/init");
    }

    @Test
    void shouldRetryConnectionErrorsWithoutDeciding() {
        server.answer("GET /_floci/health", 200, "{\"status\":\"UP\"}");
        AtomicInteger calls = new AtomicInteger();
        // The first two calls hit a closed port, as while the container is still starting
        Supplier<String> baseUrl = () -> calls.incrementAndGet() <= 2 ? "http://127.0.0.1:1" : server.baseUrl();
        ControlPlane controlPlane = new ControlPlane(GCP, baseUrl, POLL_INTERVAL);

        controlPlane.awaitReady(Readiness.health(), TIMEOUT);

        assertThat(controlPlane.getMode()).isEqualTo(Mode.CONTRACT);
        assertThat(server.requests()).containsExactly("GET /_floci/health");
    }

    @Test
    void shouldKeepWaitingWhileHealthReportsDown() {
        String down = "{\"status\":\"DOWN\",\"cloud\":\"az\",\"problems\":{\"cosmos\":\"sidecar failed\"}}";
        server.answerInTurn("GET /_floci/health", 503, down, 503, down, 200, "{\"status\":\"UP\",\"cloud\":\"az\"}");
        ControlPlane controlPlane = controlPlane(AZ);

        controlPlane.awaitReady(Readiness.health(), TIMEOUT);

        assertThat(server.requests()).hasSize(3).allMatch("GET /_floci/health"::equals);
    }

    @Test
    void shouldReportDownHealthOnTimeoutWithoutTryingLegacyPaths() {
        server.answer("GET /_floci/health", 503, "{\"status\":\"DOWN\",\"problems\":{\"sql\":\"sidecar failed\"}}");
        ControlPlane controlPlane = controlPlane(GCP);

        assertThatThrownBy(() -> controlPlane.awaitReady(Readiness.health(), Duration.ofMillis(200)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("floci-gcp")
                .hasMessageContaining("HTTP 503")
                .hasMessageContaining("DOWN");
        assertThat(controlPlane.getMode()).isEqualTo(Mode.CONTRACT);
        assertThat(server.requests()).allMatch("GET /_floci/health"::equals);
    }

    @Test
    void shouldDetectOlderImageThatAnswersHealthWith503OfDisabledService() {
        // An older Floci GCP with GCS disabled routes /_floci/health to GCS and refuses it as a disabled service
        server.answer("GET /_floci/health", 503,
                "{\"error\":{\"code\":503,\"message\":\"Service gcs is not enabled.\",\"status\":\"UNAVAILABLE\"}}");
        server.answer("GET /_floci-gcp/health", 200, "{\"status\":\"UP\"}");
        ControlPlane controlPlane = controlPlane(GCP);

        controlPlane.awaitReady(Readiness.health(), TIMEOUT);

        assertThat(controlPlane.getMode()).isEqualTo(Mode.LEGACY);
        assertThat(server.requests())
                .containsExactly("GET /_floci/health", "GET /_floci-gcp/health", "GET /_floci-gcp/health");
    }

    @Test
    void shouldStayUndecidedWhileBare503AndLegacyHealthIsUnknown() {
        server.answerInTurn("GET /_floci/health", 503, "", 200, "{\"status\":\"UP\"}");
        ControlPlane controlPlane = controlPlane(GCP);

        controlPlane.awaitReady(Readiness.health(), TIMEOUT);

        assertThat(controlPlane.getMode()).isEqualTo(Mode.CONTRACT);
        assertThat(server.requests())
                .containsExactly("GET /_floci/health", "GET /_floci-gcp/health", "GET /_floci/health");
    }

    @Test
    void shouldFailWhenHealthNamesAnotherCloud() {
        server.answer("GET /_floci/health", 200, "{\"status\":\"UP\",\"cloud\":\"az\"}");
        ControlPlane controlPlane = controlPlane(AWS);

        assertThatThrownBy(() -> controlPlane.awaitReady(Readiness.initReady(), TIMEOUT))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("port 4566 answered as floci-az, expected floci (aws)");
    }

    @Test
    void shouldFallBackToLegacyResetOn404WhenHealthCannotTell() {
        server.answer("GET /_floci/health", 200, "{\"status\":\"UP\"}");
        server.answer("POST /_floci/state/reset", 404, "");
        server.answer("POST /_admin/reset", 204, "");
        ControlPlane controlPlane = controlPlane(AZ);

        controlPlane.awaitReady(Readiness.health(), TIMEOUT);
        assertThat(controlPlane.getMode()).isEqualTo(Mode.UNDETECTED);
        controlPlane.reset();
        controlPlane.reset();

        assertThat(controlPlane.getMode()).isEqualTo(Mode.LEGACY);
        assertThat(server.requests()).containsExactly(
                "GET /_floci/health", "POST /_floci/state/reset", "POST /_admin/reset", "POST /_admin/reset");
    }

    @Test
    void shouldWaitOnHealthWhenOlderAzImageHasNoInitPath() {
        server.answer("GET /_floci/health", 200, "{\"status\":\"UP\"}");
        ControlPlane controlPlane = controlPlane(AZ);

        controlPlane.awaitReady(Readiness.initReady(), TIMEOUT);

        assertThat(controlPlane.getMode()).isEqualTo(Mode.LEGACY);
        assertThat(server.requests()).containsExactly("GET /_floci/health", "GET /_floci/init", "GET /_floci/health");
    }

    @Test
    void shouldWaitOnContractInitWhenAzImageServesIt() {
        server.answer("GET /_floci/health", 200, "{\"status\":\"UP\",\"cloud\":\"az\"}");
        server.answerInTurn("GET /_floci/init",
                200, "{\"completed\":{\"ready\":false}}",
                200, "{\"completed\":{\"ready\":true}}");
        ControlPlane controlPlane = controlPlane(AZ);

        controlPlane.awaitReady(Readiness.initReady(), TIMEOUT);

        assertThat(controlPlane.getMode()).isEqualTo(Mode.UNDETECTED);
        assertThat(server.requests()).containsExactly("GET /_floci/health", "GET /_floci/init", "GET /_floci/init");
    }

    @Test
    void shouldFailLazyCallWhenHealthNamesAnotherCloudAndHealthCannotTell() {
        server.answer("GET /_floci/health", 200, "{\"status\":\"UP\",\"cloud\":\"gcp\"}");
        server.answer("POST /_floci/state/reset", 200, "{}");
        ControlPlane controlPlane = controlPlane(AZ);

        assertThatThrownBy(controlPlane::reset)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("port 4577 answered as floci-gcp, expected floci-az (az)");
        assertThat(server.requests()).containsExactly("GET /_floci/health");
    }

    @Test
    void shouldCheckCloudOnceBeforeLazyCallsWhenHealthCannotTell() {
        server.answer("GET /_floci/health", 200, "{\"status\":\"UP\",\"cloud\":\"aws\"}");
        server.answer("POST /_floci/state/reset", 200, "{}");
        ControlPlane controlPlane = controlPlane(AWS);

        controlPlane.reset();
        controlPlane.reset();

        assertThat(server.requests()).containsExactly(
                "GET /_floci/health", "POST /_floci/state/reset", "POST /_floci/state/reset");
    }

    @Test
    void shouldUseContractResetWhenHealthCannotTell() {
        server.answer("GET /_floci/health", 200, "{\"status\":\"UP\",\"cloud\":\"az\"}");
        server.answer("POST /_floci/state/reset", 200, "{\"status\":\"OK\"}");
        ControlPlane controlPlane = controlPlane(AZ);

        controlPlane.awaitReady(Readiness.health(), TIMEOUT);
        controlPlane.reset();

        assertThat(controlPlane.getMode()).isEqualTo(Mode.CONTRACT);
        assertThat(server.requests()).containsExactly("GET /_floci/health", "POST /_floci/state/reset");
    }

    @Test
    void shouldReadLegacyCertificateOfOlderAwsImage() {
        server.answer("GET /_floci/health", 200, "{\"version\":\"2.3.0\"}");
        server.answer("GET /_floci/init", 200, "{\"completed\":{\"ready\":true}}");
        server.answer("GET /_floci/tls-cert", 404, "");
        server.answer("GET /_floci/ca.pem", 200, PEM);
        ControlPlane controlPlane = controlPlane(AWS);

        controlPlane.awaitReady(Readiness.initReady(), TIMEOUT);

        assertThat(controlPlane.tlsCertificate()).contains(PEM);
        assertThat(controlPlane.getMode()).isEqualTo(Mode.LEGACY);
        assertThat(server.requests()).containsExactly(
                "GET /_floci/health", "GET /_floci/init", "GET /_floci/tls-cert", "GET /_floci/ca.pem");
    }

    @Test
    void shouldReportNoCertificateEndpointOnOlderOciImage() {
        server.answer("GET /_floci/health", 404, "");
        server.answer("GET /_floci-oci/health", 200, "{\"status\":\"UP\"}");
        ControlPlane controlPlane = controlPlane(OCI);

        assertThat(controlPlane.tlsCertificate()).isEmpty();
        assertThat(controlPlane.getMode()).isEqualTo(Mode.LEGACY);
        assertThat(server.requests()).containsExactly("GET /_floci/health");
    }

    @Test
    void shouldDetectLazilyWhenNotWaitedFor() {
        server.answer("GET /_floci/health", 404, "");
        server.answer("POST /_floci-gcp/state/reset", 200, "{}");
        ControlPlane controlPlane = controlPlane(GCP);

        controlPlane.reset();

        assertThat(controlPlane.getMode()).isEqualTo(Mode.LEGACY);
        assertThat(server.requests()).containsExactly("GET /_floci/health", "POST /_floci-gcp/state/reset");
    }

    @Test
    void shouldFailOnNon2xxReset() {
        server.answer("GET /_floci/health", 200, "{}");
        server.answer("POST /_floci/state/reset", 500, "boom");
        ControlPlane controlPlane = controlPlane(GCP);

        assertThatThrownBy(controlPlane::reset)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("HTTP 500")
                .hasMessageContaining("/_floci/state/reset")
                .hasMessageContaining("boom");
    }

    @Test
    void shouldReportUnavailableCertificate() {
        server.answer("GET /_floci/health", 200, "{}");
        server.answer("GET /_floci/tls-cert", 404, "{\"error\":\"TLS is not enabled\"}");
        ControlPlane controlPlane = controlPlane(GCP);

        assertThatThrownBy(controlPlane::tlsCertificate)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("TLS certificate not available")
                .hasMessageContaining("TLS is not enabled");
        assertThat(server.requests()).containsExactly("GET /_floci/health", "GET /_floci/tls-cert");
    }

    @Test
    void shouldForgetDetectedMode() {
        server.answer("GET /_floci/health", 404, "");
        server.answer("GET /_floci-gcp/health", 200, "{}");
        ControlPlane controlPlane = controlPlane(GCP);
        controlPlane.awaitReady(Readiness.health(), TIMEOUT);

        controlPlane.forget();

        assertThat(controlPlane.getMode()).isEqualTo(Mode.UNDETECTED);
    }

    @Test
    void shouldRequireCompletedReadyRatherThanAnUnrelatedOrMalformedField() {
        server.answer("GET /_floci/health", 200, "{\"status\":\"UP\",\"cloud\":\"gcp\"}");
        server.answerInTurn("GET /_floci/init", 200, "{\"ready\":true}",
                200, "{\"completed\":{\"ready\":true}}");
        controlPlane(GCP).awaitReady(Readiness.initReady(), TIMEOUT);
        assertThat(server.requests()).containsExactly("GET /_floci/health", "GET /_floci/init", "GET /_floci/init");
        for (String body : List.of("{", "{}", "null", "{\"completed\":{\"ready\":true}} garbage", "{\"completed\":{\"ready\":\"true\"}}",
                "{\"completed\":{\"ready\":1}}", "{\"scripts\":{\"ready\":true}}")) {
            assertThat(Readiness.initReady().isReady(new ControlPlane.Response(
                    java.net.URI.create(server.baseUrl()), 200, body))).isFalse();
        }
    }

    @Test
    void shouldWaitForLegacyHealthBeforeReadyInit() {
        server.answer("GET /_floci/health", 404, "");
        server.answerInTurn("GET /_floci-gcp/health", 503, "{\"status\":\"DOWN\"}",
                200, "{\"status\":\"UP\",\"cloud\":\"gcp\"}");
        server.answer("GET /_floci-gcp/init", 200, "{\"completed\":{\"ready\":true}}");

        controlPlane(GCP).awaitReady(Readiness.initReady(), TIMEOUT);

        assertThat(server.requests()).containsExactly("GET /_floci/health", "GET /_floci-gcp/health",
                "GET /_floci-gcp/health", "GET /_floci-gcp/init");
    }

    @Test
    void shouldRejectAnotherCloudOnLegacyHealthBeforeInit() {
        server.answer("GET /_floci/health", 404, "");
        server.answer("GET /_floci-gcp/health", 200, "{\"status\":\"UP\",\"cloud\":\"az\"}");
        server.answer("GET /_floci-gcp/init", 200, "{\"completed\":{\"ready\":true}}");

        assertThatThrownBy(() -> controlPlane(GCP).awaitReady(Readiness.initReady(), TIMEOUT))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("expected floci-gcp");
        assertThat(server.requests()).containsExactly("GET /_floci/health", "GET /_floci-gcp/health");
    }

    @Test
    void shouldWaitForHealthyBeforeProbingInit() {
        server.answerInTurn("GET /_floci/health", 503, "{\"status\":\"DOWN\"}",
                200, "{\"status\":\"UP\"}");
        server.answer("GET /_floci/init", 200, "{\"completed\":{\"ready\":true}}");
        controlPlane(GCP).awaitReady(Readiness.initReady(), TIMEOUT);
        assertThat(server.requests()).containsExactly("GET /_floci/health", "GET /_floci/health", "GET /_floci/init");
    }

    private ControlPlane controlPlane(CloudDescriptor descriptor) {
        return new ControlPlane(descriptor, server::baseUrl, POLL_INTERVAL);
    }

    private static CloudDescriptor descriptor(String name, int port, ControlPlanePaths legacy) {
        return CloudDescriptor.builder()
                .name(name)
                .image("floci/floci-" + name)
                .port(port)
                .envPrefix("FLOCI_X_")
                .legacyControlPlanePaths(legacy)
                .logLevelEnvVar("LOG")
                .networkEnvVar("NET")
                .resourceNamespaceEnvVar("NS")
                .tlsHttpsPortEnvVar("HTTPS")
                .build();
    }

    /**
     * Answers each {@code METHOD path} with a canned status and body (404 for anything else) and records every
     * request it receives.
     */
    private static final class StubServer {

        private record Answer(int status, String body) {
        }

        private final HttpServer server;
        private final Map<String, Deque<Answer>> answers = new ConcurrentHashMap<>();
        private final List<String> requests = new CopyOnWriteArrayList<>();

        StubServer() throws IOException {
            server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            server.createContext("/", exchange -> {
                String key = exchange.getRequestMethod() + " " + exchange.getRequestURI().getPath();
                requests.add(key);
                exchange.getRequestBody().readAllBytes();
                Answer answer = next(key);
                int status = answer.status();
                byte[] body = answer.body().getBytes(StandardCharsets.UTF_8);
                if (status == 204 || body.length == 0) {
                    exchange.sendResponseHeaders(status, -1);
                } else {
                    exchange.sendResponseHeaders(status, body.length);
                    try (OutputStream out = exchange.getResponseBody()) {
                        out.write(body);
                    }
                }
                exchange.close();
            });
            server.start();
        }

        /** Always answers {@code key} with this status and body. */
        void answer(String key, int status, String body) {
            answerInTurn(key, status, body);
        }

        /** Answers {@code key} with the given status/body pairs in turn, repeating the last one. */
        void answerInTurn(String key, Object... statusesAndBodies) {
            if (statusesAndBodies.length == 0 || statusesAndBodies.length % 2 != 0) {
                throw new IllegalArgumentException("expected status/body pairs, got " + statusesAndBodies.length + " values");
            }
            Deque<Answer> queue = new ArrayDeque<>();
            for (int i = 0; i < statusesAndBodies.length; i += 2) {
                queue.add(new Answer((Integer) statusesAndBodies[i], (String) statusesAndBodies[i + 1]));
            }
            answers.put(key, queue);
        }

        private synchronized Answer next(String key) {
            Deque<Answer> queue = answers.get(key);
            if (queue == null) {
                return new Answer(404, "");
            }
            return queue.size() > 1 ? queue.poll() : queue.peek();
        }

        String baseUrl() {
            return "http://" + server.getAddress().getHostString() + ":" + server.getAddress().getPort();
        }

        List<String> requests() {
            return requests;
        }

        void stop() {
            server.stop(0);
        }
    }
}
