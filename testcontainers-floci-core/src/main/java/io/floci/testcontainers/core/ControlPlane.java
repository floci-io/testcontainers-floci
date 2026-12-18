package io.floci.testcontainers.core;

import io.floci.testcontainers.core.ControlPlanePaths.Endpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.DeserializationFeature;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Client for the control plane of one running emulator: readiness, state reset and the TLS certificate.
 *
 * <p>Every call goes to the {@code /_floci} contract ({@link CloudDescriptor#getControlPlanePaths()}). An image
 * released before the contract is detected once and then keeps using the
 * {@linkplain CloudDescriptor#getLegacyControlPlanePaths() legacy paths} of its cloud:
 * <ul>
 *     <li>The signal is a {@code 404} from the contract health path. Any other answer ({@code 200}, a {@code 503}
 *     reporting {@code DOWN}, a {@code 401} from signature enforcement) means the image speaks the contract; a
 *     connection error decides nothing. The body of the {@code 404} is never inspected. A {@code 503} without the
 *     contract's {@code "status": "UP"|"DOWN"} is the one exception: an older image whose service behind that path is
 *     disabled answers like that, so the legacy health path decides.</li>
 *     <li>{@link #awaitReady(Readiness, Duration)} probes the contract health path while the emulator starts. After
 *     a {@code 404} it waits on the legacy path, where a {@code 404} only means "not up yet".</li>
 *     <li>A cloud whose legacy health path is the contract one (aws and az images serve {@code /_floci/health}
 *     either way) cannot be told apart by health. For such a cloud, each path that has a different legacy entry
 *     (az reset {@code /_admin/reset}, aws TLS certificate {@code /_floci/ca.pem}) decides for itself on its first
 *     call: a {@code 404} from the contract path is retried on the legacy path, which is kept only if it answers
 *     something other than {@code 404}.</li>
 *     <li>Waiting on such a cloud's init path: once health has answered, a {@code 404} from the contract init path
 *     means the image has none there (older az images), so readiness moves to the legacy init path, or to health
 *     if there is none.</li>
 * </ul>
 *
 * <p>Every decision is kept until {@link #forget()}, which the container calls on every start. If a caller replaces
 * the wait strategy, the first control call does the detection itself, and reads health first even where health cannot
 * tell the image generations apart. When the health answer names a {@code cloud} other than the expected one, every
 * call fails with a message naming both emulators.
 */
public final class ControlPlane {

    private static final Logger logger = LoggerFactory.getLogger(ControlPlane.class);

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration PROBE_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(60);
    private static final Duration DEFAULT_POLL_INTERVAL = Duration.ofMillis(250);
    private static final int MAX_BODY_IN_MESSAGE = 500;

    private static final Set<String> CLOUDS = Set.of("aws", "az", "gcp", "oci");
    private static final Pattern CONTRACT_STATUS = Pattern.compile("\"status\"\\s*:\\s*\"(UP|DOWN)\"");
    private static final Pattern CLOUD_FIELD = Pattern.compile("\"cloud\"\\s*:\\s*\"([^\"]*)\"");

    /**
     * Which control-plane paths a running emulator answers on.
     */
    public enum Mode {
        /** Not known yet: nothing has answered. */
        UNDETECTED,
        /** The image serves the {@code /_floci} contract. */
        CONTRACT,
        /** The image predates the contract; the cloud's legacy paths (or, for aws and az, at least one) are used. */
        LEGACY
    }

    /**
     * One HTTP answer of the control plane.
     *
     * @param uri        the URI that was called
     * @param statusCode the HTTP status code
     * @param body       the response body
     */
    public record Response(URI uri, int statusCode, String body) {

        /**
         * Returns whether the status is {@code 404}.
         *
         * @return {@code true} for a {@code 404}
         */
        public boolean isNotFound() {
            return statusCode == 404;
        }

        /**
         * Returns whether the status is in the {@code 2xx} range.
         *
         * @return {@code true} for a {@code 2xx}
         */
        public boolean isSuccessful() {
            return statusCode / 100 == 2;
        }

        @Override
        public String toString() {
            String shortBody = body.length() > MAX_BODY_IN_MESSAGE ? body.substring(0, MAX_BODY_IN_MESSAGE) + "…" : body;
            return "HTTP " + statusCode + " from " + uri + (shortBody.isBlank() ? "" : ": " + shortBody);
        }
    }

    /**
     * What a container waits for before it counts as started: an endpoint and the answer that means "ready".
     */
    public static final class Readiness {

        private static final ObjectMapper JSON = new ObjectMapper()
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

        private final Endpoint endpoint;
        private final Predicate<Response> ready;
        private final boolean requireHealthy;

        private Readiness(Endpoint endpoint, Predicate<Response> ready) {
            this(endpoint, ready, false);
        }

        private Readiness(Endpoint endpoint, Predicate<Response> ready, boolean requireHealthy) {
            this.endpoint = endpoint;
            this.ready = ready;
            this.requireHealthy = requireHealthy;
        }

        /**
         * Ready once the health path answers {@code 200}. A {@code 503} (the emulator reports itself {@code DOWN})
         * keeps waiting.
         *
         * @return the readiness
         */
        public static Readiness health() {
            return new Readiness(Endpoint.HEALTH, response -> response.statusCode() == 200);
        }

        /**
         * Ready once the init path answers {@code 200} with {@code "ready": true}, i.e. the ready-stage startup hooks
         * have run. On an image without an init path, health readiness applies instead.
         *
         * @return the readiness
         */
        public static Readiness initReady() {
            return new Readiness(Endpoint.INIT, response -> {
                if (response.statusCode() != 200) {
                    return false;
                }
                try {
                    var ready = JSON.readTree(response.body()).path("completed").path("ready");
                    return ready.isBoolean() && ready.booleanValue();
                } catch (IOException e) {
                    return false;
                }
            }, true);
        }

        /**
         * Ready once the init path gives an answer {@code ready} accepts. On an image without an init path, health
         * readiness applies instead.
         *
         * @param ready the test for a ready answer
         * @return the readiness
         */
        public static Readiness init(Predicate<Response> ready) {
            return new Readiness(Endpoint.INIT, Objects.requireNonNull(ready, "ready"));
        }

        Endpoint getEndpoint() {
            return endpoint;
        }

        /**
         * Tests an endpoint response against this readiness rule.
         *
         * @param response the endpoint response
         * @return whether the readiness rule accepts it
         */
        public boolean isReady(Response response) {
            return ready.test(response);
        }
    }

    private final CloudDescriptor descriptor;
    private final Supplier<String> baseUrl;
    private final HttpClient httpClient;
    private final Duration pollInterval;

    private volatile Mode mode = Mode.UNDETECTED;

    // whether a health answer has been checked for naming another cloud since the last forget()
    private volatile boolean cloudChecked;

    // per endpoint, for a cloud whose health cannot tell a pre-contract image: whether its legacy path is used
    private final Map<Endpoint, Boolean> legacyPathChoices = new ConcurrentHashMap<>();

    /**
     * Creates a control-plane client.
     *
     * @param descriptor the description of the emulator, with its contract and legacy paths
     * @param baseUrl    supplies the plain-HTTP base URL of the running emulator (e.g. {@code http://localhost:32781});
     *                   plain HTTP keeps working on the emulator port while TLS is enabled
     */
    public ControlPlane(CloudDescriptor descriptor, Supplier<String> baseUrl) {
        this(descriptor, baseUrl, DEFAULT_POLL_INTERVAL);
    }

    ControlPlane(CloudDescriptor descriptor, Supplier<String> baseUrl, Duration pollInterval) {
        this.descriptor = Objects.requireNonNull(descriptor, "descriptor");
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
        this.pollInterval = pollInterval;
        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(CONNECT_TIMEOUT)
                .build();
    }

    /**
     * Returns which paths the emulator has been detected to answer on.
     *
     * @return the current mode
     */
    public Mode getMode() {
        return mode;
    }

    /**
     * Drops the detected mode, e.g. before the container starts again.
     */
    public void forget() {
        mode = Mode.UNDETECTED;
        cloudChecked = false;
        legacyPathChoices.clear();
    }

    /**
     * Waits until the emulator is ready, detecting a pre-contract image on the way.
     *
     * @param readiness what to wait for
     * @param timeout   how long to wait at most
     * @throws IllegalStateException if the emulator is not ready in time, or answers as another cloud
     */
    public void awaitReady(Readiness readiness, Duration timeout) {
        long deadline = System.nanoTime() + timeout.toNanos();
        boolean probed = false;
        Object lastAnswer = "no answer";

        while (true) {
            try {
                if (!probed) {
                    Response health = get(mode == Mode.LEGACY
                            ? descriptor.getLegacyControlPlanePaths().getHealthPath()
                            : descriptor.getHealthPath(), PROBE_TIMEOUT);
                    lastAnswer = health;
                    if (mode == Mode.LEGACY) {
                        if (!health.isNotFound()) {
                            checkCloud(health);
                        }
                        probed = !readiness.requireHealthy || health.statusCode() == 200;
                        if (readiness.getEndpoint() == Endpoint.HEALTH && readiness.isReady(health)) {
                            return;
                        }
                    } else if (isHealthDecisive()) {
                        Mode detected = classify(health);
                        if (detected == Mode.LEGACY) {
                            probed = !readiness.requireHealthy;
                            continue;
                        }
                        if (detected == Mode.CONTRACT) {
                            probed = !readiness.requireHealthy || health.statusCode() == 200;
                            if (readiness.getEndpoint() == Endpoint.HEALTH && readiness.isReady(health)) {
                                return;
                            }
                        }
                    } else if (!health.isNotFound()) {
                        // The image serves this health path either way, so a 404 only means "not up yet"
                        probed = !readiness.requireHealthy || health.statusCode() == 200;
                        checkCloud(health);
                        if (readiness.getEndpoint() == Endpoint.HEALTH && readiness.isReady(health)) {
                            return;
                        }
                    }
                } else {
                    ReadinessTarget target = readinessTarget(readiness);
                    Response response = get(target.path, PROBE_TIMEOUT);
                    lastAnswer = response;
                    if (target.endpoint == Endpoint.HEALTH) {
                        checkCloud(response);
                    }
                    if (target.readiness.isReady(response)) {
                        return;
                    }
                    if (response.isNotFound() && switchReadinessToLegacy(target, response)) {
                        continue;
                    }
                }
            } catch (IOException e) {
                lastAnswer = e;
            }

            if (System.nanoTime() - deadline >= 0) {
                throw new IllegalStateException("Timed out after " + timeout.toSeconds() + "s waiting for "
                        + emulatorName(descriptor.getName()) + " to be ready (control plane " + mode + "); last answer: "
                        + lastAnswer);
            }
            sleep(pollInterval);
        }
    }

    /**
     * Resets the state of the emulator: every resource created so far is removed. Any {@code 2xx} answer counts as
     * success (the contract answers {@code 200}, Floci Azure's legacy path {@code 204}).
     *
     * @throws IllegalStateException if the emulator does not answer with a {@code 2xx} status, or its image serves no
     *                               reset endpoint
     */
    public void reset() {
        Response response;
        try {
            response = call(Endpoint.RESET, REQUEST_TIMEOUT).orElseThrow(() -> notAvailable("state reset"));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to reset " + emulatorName(descriptor.getName()) + " via "
                    + baseUrl.get(), e);
        }
        if (!response.isSuccessful()) {
            throw new IllegalStateException("Failed to reset " + emulatorName(descriptor.getName()) + ": " + response);
        }
    }

    /**
     * Fetches the PEM certificate HTTPS clients have to trust.
     *
     * @return the PEM certificate, or empty if the image serves no certificate endpoint
     * @throws IllegalStateException if the endpoint does not answer {@code 200} (e.g. TLS is not enabled)
     * @throws UncheckedIOException  if the emulator cannot be reached
     */
    public Optional<String> tlsCertificate() {
        Optional<Response> response;
        try {
            response = call(Endpoint.TLS_CERT, REQUEST_TIMEOUT);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to fetch the TLS certificate of "
                    + emulatorName(descriptor.getName()), e);
        }
        if (response.isPresent() && response.get().statusCode() != 200) {
            throw new IllegalStateException("TLS certificate not available: " + response.get());
        }
        return response.map(Response::body);
    }

    /**
     * Calls one endpoint on the paths the image answers on, detecting the mode first if needed.
     *
     * @return the answer, or empty if the detected image does not serve the endpoint
     */
    private Optional<Response> call(Endpoint endpoint, Duration timeout) throws IOException {
        String contractPath = descriptor.getControlPlanePaths().path(endpoint).orElseThrow();
        Optional<String> legacyPath = descriptor.getLegacyControlPlanePaths().path(endpoint);

        if (isHealthDecisive()) {
            if (detect() == Mode.LEGACY) {
                return legacyPath.isEmpty() ? Optional.empty() : Optional.of(send(endpoint, legacyPath.get(), timeout));
            }
            return Optional.of(send(endpoint, contractPath, timeout));
        }
        if (!cloudChecked) {
            // Health cannot tell this cloud's images apart, but a port answering as another cloud must still fail
            Response health = get(descriptor.getHealthPath(), PROBE_TIMEOUT);
            if (!health.isNotFound()) {
                checkCloud(health);
            }
        }
        if (legacyPath.isEmpty() || legacyPath.get().equals(contractPath)) {
            return Optional.of(send(endpoint, contractPath, timeout));
        }

        // Health cannot tell this cloud's images apart, so this path decides for itself, once
        Boolean useLegacy = legacyPathChoices.get(endpoint);
        if (useLegacy != null) {
            return Optional.of(send(endpoint, useLegacy ? legacyPath.get() : contractPath, timeout));
        }
        Response response = send(endpoint, contractPath, timeout);
        if (!response.isNotFound()) {
            legacyPathChoices.put(endpoint, false);
            if (mode == Mode.UNDETECTED) {
                mode = Mode.CONTRACT;
            }
            return Optional.of(response);
        }
        Response legacy = send(endpoint, legacyPath.get(), timeout);
        if (legacy.isNotFound()) {
            // Neither path knows it: decide nothing and report the contract answer
            return Optional.of(response);
        }
        legacyPathChoices.put(endpoint, true);
        switchToLegacy(response);
        return Optional.of(legacy);
    }

    /**
     * Returns the mode, probing the contract health path once if it is undetected and health can tell.
     */
    private Mode detect() throws IOException {
        if (mode == Mode.UNDETECTED && isHealthDecisive()) {
            classify(get(descriptor.getHealthPath(), PROBE_TIMEOUT));
        }
        return mode;
    }

    /**
     * Decides the mode from an answer of the contract health path, for a cloud whose legacy health path differs, and
     * records it: a {@code 404} means legacy; any other answer means contract, except a {@code 503} without the
     * contract's {@code "status": "UP"|"DOWN"}. An older image answers {@code /_floci/health} like that when the
     * service it routes the path to is disabled (Floci GCP with GCS off); its legacy health path then decides.
     *
     * @return the recorded mode, or {@link Mode#UNDETECTED} if neither path decides yet
     */
    private Mode classify(Response contractHealth) throws IOException {
        if (contractHealth.isNotFound()) {
            switchToLegacy(contractHealth);
        } else if (contractHealth.statusCode() == 503 && !CONTRACT_STATUS.matcher(contractHealth.body()).find()) {
            Response legacyHealth = get(descriptor.getLegacyControlPlanePaths().getHealthPath(), PROBE_TIMEOUT);
            if (legacyHealth.isNotFound()) {
                return Mode.UNDETECTED;
            }
            switchToLegacy(contractHealth);
        } else {
            checkCloud(contractHealth);
            mode = Mode.CONTRACT;
        }
        return mode;
    }

    private ReadinessTarget readinessTarget(Readiness readiness) {
        boolean legacy = mode == Mode.LEGACY
                || Boolean.TRUE.equals(legacyPathChoices.get(readiness.getEndpoint()));
        ControlPlanePaths paths = legacy
                ? descriptor.getLegacyControlPlanePaths()
                : descriptor.getControlPlanePaths();
        Optional<String> path = paths.path(readiness.getEndpoint());
        if (path.isPresent()) {
            return new ReadinessTarget(readiness.getEndpoint(), path.get(), readiness);
        }
        // e.g. an older Floci Azure image has no init endpoint: wait for health instead
        return new ReadinessTarget(Endpoint.HEALTH, paths.getHealthPath(), Readiness.health());
    }

    /**
     * For a cloud whose health cannot tell a pre-contract image: once health has answered, a {@code 404} from the
     * contract path of a non-health readiness endpoint (e.g. {@code /_floci/init} on an older Floci Azure image)
     * means the image does not serve it there. Readiness then moves to the legacy path, or to health if the image
     * has none.
     *
     * @return whether readiness moved, so the next poll should go out at once
     */
    private boolean switchReadinessToLegacy(ReadinessTarget target, Response notFound) {
        Endpoint endpoint = target.endpoint;
        if (isHealthDecisive() || endpoint == Endpoint.HEALTH || legacyPathChoices.containsKey(endpoint)) {
            return false;
        }
        Optional<String> legacyPath = descriptor.getLegacyControlPlanePaths().path(endpoint);
        if (legacyPath.isPresent() && legacyPath.get().equals(target.path)) {
            return false;
        }
        legacyPathChoices.put(endpoint, true);
        switchToLegacy(notFound);
        return true;
    }

    /**
     * Whether a {@code 404} from the contract health path identifies a pre-contract image, i.e. the cloud's legacy
     * health path differs from the contract one.
     */
    private boolean isHealthDecisive() {
        return !descriptor.getLegacyControlPlanePaths().getHealthPath().equals(descriptor.getHealthPath());
    }

    private void switchToLegacy(Response notFound) {
        if (mode != Mode.LEGACY) {
            mode = Mode.LEGACY;
            logger.info("{} answered {}: a pre-contract image, using the legacy control-plane paths {}",
                    emulatorName(descriptor.getName()), notFound, descriptor.getLegacyControlPlanePaths());
        }
    }

    /**
     * Fails if a health answer names another cloud than the expected one.
     */
    private void checkCloud(Response health) {
        String expected = descriptor.getName();
        if (!CLOUDS.contains(expected)) {
            cloudChecked = true;
            return;
        }
        Matcher matcher = CLOUD_FIELD.matcher(health.body());
        if (matcher.find() && CLOUDS.contains(matcher.group(1)) && !matcher.group(1).equals(expected)) {
            throw new IllegalStateException(String.format("port %d answered as %s, expected %s (%s)",
                    descriptor.getPort(), emulatorName(matcher.group(1)), emulatorName(expected), expected));
        }
        cloudChecked = true;
    }

    private Response send(Endpoint endpoint, String path, Duration timeout) throws IOException {
        return endpoint == Endpoint.RESET ? post(path, timeout) : get(path, timeout);
    }

    private Response get(String path, Duration timeout) throws IOException {
        return send(HttpRequest.newBuilder(uri(path)).GET().timeout(timeout).build());
    }

    private Response post(String path, Duration timeout) throws IOException {
        return send(HttpRequest.newBuilder(uri(path)).POST(HttpRequest.BodyPublishers.noBody()).timeout(timeout).build());
    }

    private Response send(HttpRequest request) throws IOException {
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return new Response(request.uri(), response.statusCode(), response.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while calling " + request.uri(), e);
        }
    }

    private URI uri(String path) {
        return URI.create(baseUrl.get() + path);
    }

    private IllegalStateException notAvailable(String what) {
        return new IllegalStateException("The " + what + " endpoint is not available on this "
                + emulatorName(descriptor.getName()) + " image (it predates the /_floci control plane)");
    }

    /**
     * Returns the name of the emulator of a cloud: {@code floci} for AWS, {@code floci-<cloud>} otherwise.
     */
    static String emulatorName(String cloud) {
        return "aws".equals(cloud) ? "floci" : "floci-" + cloud;
    }

    private static void sleep(Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for Floci", e);
        }
    }

    private record ReadinessTarget(Endpoint endpoint, String path, Readiness readiness) {
    }
}
