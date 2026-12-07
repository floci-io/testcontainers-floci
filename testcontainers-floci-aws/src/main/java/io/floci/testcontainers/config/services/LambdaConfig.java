package io.floci.testcontainers.config.services;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.testcontainers.containers.Container;

/**
 * Configuration for Lambda-specific container settings.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * LambdaConfig config = LambdaConfig.builder()
 *     .enabled(true)
 *     .runtimeApiPortRange(12000, 10)
 *     .defaultMemoryMb(256)
 *     .build();
 * }</pre>
 */
public class LambdaConfig extends AbstractServiceConfig<LambdaConfig.Builder> {

    private static final boolean DEFAULT_EPHEMERAL = false;
    private static final boolean DEFAULT_EXPOSE_RUNTIME_PORTS = false;
    private static final int DEFAULT_MEMORY_MB = 128;
    private static final int DEFAULT_TIMEOUT_SECONDS = 3;
    private static final boolean DEFAULT_DURABLE_SWEEP_ENABLED = true;
    private static final long DEFAULT_DURABLE_SWEEP_INTERVAL_SECONDS = 1L;
    private static final int DEFAULT_RUNTIME_API_BASE_PORT = 12000;
    private static final int DEFAULT_RUNTIME_API_PORTS_COUNT = 10;
    private static final int DEFAULT_POLL_INTERVAL_MS = 1000;
    private static final int DEFAULT_CONTAINER_IDLE_TIMEOUT_SECONDS = 300;
    private static final int DEFAULT_REGION_CONCURRENCY_LIMIT = 1000;
    private static final int DEFAULT_UNRESERVED_CONCURRENCY_MIN = 100;
    private static final String DEFAULT_ECR_BASE_URI = "public.ecr.aws";
    private static final int DEFAULT_ZIP_MAX_ENTRIES = 100000;
    private static final int DEFAULT_ASYNC_RETRY_DELAY_SECONDS = 60;
    private static final boolean DEFAULT_HONOUR_ARCHITECTURES = false;
    private static final int DEFAULT_WARM_POOL_MAX_TOTAL = 128;
    private static final boolean DEFAULT_ACCEPT_EXTERNAL_LAYER_ARNS = false;
    private static final boolean DEFAULT_RECONCILE_CONTAINERS_ON_STARTUP = true;
    private static final int DEFAULT_INIT_TIMEOUT_SECONDS = 10;
    private static final int DEFAULT_CONTAINER_DRAIN_TIMEOUT_SECONDS = 15;

    private final boolean ephemeral;
    private final boolean exposeRuntimePorts;
    private final int defaultMemoryMb;
    private final int defaultTimeoutSeconds;
    private final boolean durableSweepEnabled;
    private final long durableSweepIntervalSeconds;
    private final String dockerNetwork;
    private final int runtimeApiBasePort;
    private final int runtimeApiPortsCount;
    private final int pollIntervalMs;
    private final int containerIdleTimeoutSeconds;
    private final int regionConcurrencyLimit;
    private final int unreservedConcurrencyMin;
    private final HotReload hotReload;
    private final ReactiveS3Sync reactiveS3Sync;
    private final String awsConfigPath;
    private final List<String> extraHosts;
    private final String ecrBaseUri;
    private final Map<String, String> runtimeImages;
    private final String containerNamePrefix;
    private final Integer codeVolumePopulateConcurrency;
    private final int zipMaxEntries;
    private final int asyncRetryDelaySeconds;
    private final boolean honourArchitectures;
    private final Integer warmPoolMaxPerFunction;
    private final int warmPoolMaxTotal;
    private final String dockerFlags;
    private final boolean acceptExternalLayerArns;
    private final boolean reconcileContainersOnStartup;
    private final int initTimeoutSeconds;
    private final int containerDrainTimeoutSeconds;

    private LambdaConfig(Builder builder) {
        super(builder);
        this.ephemeral = builder.ephemeral;
        this.exposeRuntimePorts = builder.exposeRuntimePorts;
        this.defaultMemoryMb = builder.defaultMemoryMb;
        this.defaultTimeoutSeconds = builder.defaultTimeoutSeconds;
        this.durableSweepEnabled = builder.durableSweepEnabled;
        this.durableSweepIntervalSeconds = builder.durableSweepIntervalSeconds;
        this.dockerNetwork = builder.dockerNetwork;
        this.runtimeApiBasePort = builder.runtimeApiBasePort;
        this.runtimeApiPortsCount = builder.runtimeApiPortsCount;
        this.pollIntervalMs = builder.pollIntervalMs;
        this.containerIdleTimeoutSeconds = builder.containerIdleTimeoutSeconds;
        this.regionConcurrencyLimit = builder.regionConcurrencyLimit;
        this.unreservedConcurrencyMin = builder.unreservedConcurrencyMin;
        this.hotReload = builder.hotReload;
        this.reactiveS3Sync = builder.reactiveS3Sync;
        this.awsConfigPath = builder.awsConfigPath;
        this.extraHosts = builder.extraHosts;
        this.ecrBaseUri = builder.ecrBaseUri;
        this.runtimeImages = builder.runtimeImages;
        this.containerNamePrefix = builder.containerNamePrefix;
        this.codeVolumePopulateConcurrency = builder.codeVolumePopulateConcurrency;
        this.zipMaxEntries = builder.zipMaxEntries;
        this.asyncRetryDelaySeconds = builder.asyncRetryDelaySeconds;
        this.honourArchitectures = builder.honourArchitectures;
        this.warmPoolMaxPerFunction = builder.warmPoolMaxPerFunction;
        this.warmPoolMaxTotal = builder.warmPoolMaxTotal;
        this.dockerFlags = builder.dockerFlags;
        this.acceptExternalLayerArns = builder.acceptExternalLayerArns;
        this.reconcileContainersOnStartup = builder.reconcileContainersOnStartup;
        this.initTimeoutSeconds = builder.initTimeoutSeconds;
        this.containerDrainTimeoutSeconds = builder.containerDrainTimeoutSeconds;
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
    @Override
    public Builder toBuilder() {
        return new Builder(this);
    }

    /**
     * Returns whether Lambda containers are removed after each invocation.
     *
     * @return {@code true} if containers are ephemeral
     */
    public boolean isEphemeral() {
        return ephemeral;
    }

    /**
     * Returns whether the Lambda Runtime API ports should be exposed on the host machine.
     *
     * @return {@code true} if Runtime API ports are exposed
     */
    public boolean isExposeRuntimePorts() {
        return exposeRuntimePorts;
    }

    /**
     * Returns the default memory size for Lambda functions in megabytes.
     *
     * @return memory in MB
     */
    public int getDefaultMemoryMb() {
        return defaultMemoryMb;
    }

    /**
     * Returns the default timeout for Lambda function invocations in seconds.
     *
     * @return timeout in seconds
     */
    public int getDefaultTimeoutSeconds() {
        return defaultTimeoutSeconds;
    }

    /**
     * Returns whether the background sweep that fires durable execution timers runs.
     *
     * <p>These timers are waits, step retries, execution timeouts and retention expiry of durable
     * functions. When off, timers are recorded but never fire.
     *
     * @return {@code true} if the durable execution timer sweep runs
     */
    public boolean isDurableSweepEnabled() {
        return durableSweepEnabled;
    }

    /**
     * Returns how often, in seconds, the durable execution timer sweep runs.
     *
     * <p>Durable waits are whole seconds, so the default of one second bounds their lateness.
     *
     * @return the durable sweep interval in seconds
     */
    public long getDurableSweepIntervalSeconds() {
        return durableSweepIntervalSeconds;
    }

    /**
     * Returns the Docker network used for Lambda containers, or {@code null} if not set.
     *
     * @return the Docker network name, or {@code null}
     */
    public String getDockerNetwork() {
        return dockerNetwork;
    }

    /**
     * Returns the base port for the Lambda Runtime API port range.
     *
     * <p>Floci reserves 12000-12499 for this pool; the default here only claims the first
     * {@value DEFAULT_RUNTIME_API_PORTS_COUNT} of those.
     *
     * @return the base port
     */
    public int getRuntimeApiBasePort() {
        return runtimeApiBasePort;
    }

    /**
     * Returns the number of ports allocated for the Lambda Runtime API.
     *
     * @return the port count
     */
    public int getRuntimeApiPortsCount() {
        return runtimeApiPortsCount;
    }

    /**
     * Returns the highest port for the Lambda Runtime API port range.
     *
     * @return the highest port in the range
     */
    public int getRuntimeApiMaxPort() {
        return runtimeApiBasePort + runtimeApiPortsCount - 1;
    }

    /**
     * Returns the poll interval in milliseconds for Lambda container status checks.
     *
     * @return interval in milliseconds
     */
    public int getPollIntervalMs() {
        return pollIntervalMs;
    }

    /**
     * Returns the idle timeout in seconds after which unused Lambda containers are
     * cleaned up.
     *
     * @return timeout in seconds
     */
    public int getContainerIdleTimeoutSeconds() {
        return containerIdleTimeoutSeconds;
    }

    /**
     * Returns the per-region concurrent executions ceiling.
     *
     * @return the region concurrency limit
     */
    public int getRegionConcurrencyLimit() {
        return regionConcurrencyLimit;
    }

    /**
     * Returns the minimum unreserved concurrency that must remain after
     * {@code PutFunctionConcurrency}.
     *
     * @return the unreserved concurrency minimum
     */
    public int getUnreservedConcurrencyMin() {
        return unreservedConcurrencyMin;
    }

    /**
     * Returns the hot-reload configuration for development workflows.
     *
     * @return the hot-reload configuration
     */
    public HotReload getHotReload() {
        return hotReload;
    }

    /**
     * Returns the reactive S3 sync configuration: whether uploading a new object to the S3 bucket and key a function
     * was deployed from re-deploys that function.
     *
     * @return the reactive S3 sync configuration
     */
    public ReactiveS3Sync getReactiveS3Sync() {
        return reactiveS3Sync;
    }

    /**
     * Returns the host path to bind-mount (read-only) into Lambda containers at
     * {@code /opt/aws-config}, or {@code null} if not set.
     *
     * <p>When present, no AWS credential env vars are injected; instead
     * {@code AWS_SHARED_CREDENTIALS_FILE} and {@code AWS_CONFIG_FILE} are set to point
     * at the mounted files, ensuring SDK discovery works regardless of container HOME.
     * When absent, a function whose execution role exists in Floci receives temporary
     * credentials for that role. Functions with an unknown role retain the compatibility
     * fallback to Floci's own AWS credential environment or {@code test/test/test}.
     * Blank values are treated as absent.
     *
     * @return the AWS config path, or {@code null} if not configured
     */
    public String getAwsConfigPath() {
        return awsConfigPath;
    }

    /**
     * Returns the extra {@code /etc/hosts} entries added to every Lambda container, as
     * "hostname:ip" pairs, or {@link Optional#empty()} if none are configured.
     *
     * <p>The ip may be the literal {@code host-gateway} to map to the Docker host,
     * mirroring {@code docker run --add-host hostname:host-gateway}.
     *
     * @return the extra hosts entries, or {@link Optional#empty()} if none are configured
     */
    public Optional<List<String>> getExtraHosts() {
        return Optional.ofNullable(extraHosts);
    }

    /**
     * Returns the registry host (optionally with a path prefix) that Lambda runtime images are pulled
     * from, e.g. {@code public.ecr.aws} produces {@code public.ecr.aws/lambda/python:3.12}.
     *
     * @return the ECR base URI (default {@value DEFAULT_ECR_BASE_URI})
     */
    public String getEcrBaseUri() {
        return ecrBaseUri;
    }

    /**
     * Returns the full image references that override the default image of individual runtimes, keyed
     * by Lambda runtime identifier (e.g. {@code python3.12}).
     *
     * <p>Runtimes without an entry keep the image derived from {@link #getEcrBaseUri()}. The overrides
     * apply to zip-based functions only; image-package functions are unaffected.
     *
     * @return the per-runtime image overrides, empty if none are configured
     */
    public Map<String, String> getRuntimeImages() {
        return runtimeImages;
    }

    /**
     * Base name prefix for the containers and code volumes Lambda spawns, replacing the
     * default {@code floci} (e.g. prefix {@code acme} names containers
     * {@code acme-<function>-<id>} and code volumes {@code acme-code-<function>-<hash>}).
     * Must be a valid Docker name segment ({@code [A-Za-z0-9][A-Za-z0-9_.-]*}); invalid
     * values are ignored with a warning. Unset or blank falls back to {@code floci}.
     *
     * @return the container name prefix, or {@link Optional#empty()} if not configured
     */
    public Optional<String> getContainerNamePrefix() {
        return Optional.ofNullable(containerNamePrefix);
    }

    /**
     * Returns the maximum number of concurrent first-time code-volume populates, or
     * {@link Optional#empty()} to let Floci derive {@code max(2, availableProcessors() / 2)}.
     *
     * <p>Populating streams a large function's unpacked code into a helper container, so a
     * burst of them can overwhelm the Docker daemon; this caps how many run at once. The
     * derivation reads the JVM's view of the cgroup CPU quota, so a CPU-constrained Floci
     * container collapses the cap to 2 and concurrent cold starts of distinct functions
     * serialize into pairs. Set this to decouple the cap from the CPU allocation. Values
     * below 1 are ignored by Floci with a warning rather than deadlocking every populate.
     *
     * @return the code-volume populate concurrency cap, or {@link Optional#empty()} if not configured
     */
    public Optional<Integer> getCodeVolumePopulateConcurrency() {
        return Optional.ofNullable(codeVolumePopulateConcurrency);
    }

    /**
     * Returns the maximum number of entries accepted in a Lambda ZIP archive.
     *
     * @return the maximum number of entries accepted in a Lambda ZIP archive
     */
    public int getZipMaxEntries() {
        return zipMaxEntries;
    }

    /**
     * Returns the number of seconds before the first retry of a failed asynchronous invocation.
     *
     * <p>Retry n waits n times this, so the default matches AWS: one minute, then two. Zero retries back to
     * back.
     *
     * @return the number of seconds before the first retry of a failed asynchronous invocation
     */
    public int getAsyncRetryDelaySeconds() {
        return asyncRetryDelaySeconds;
    }

    /**
     * Returns whether Docker Lambda containers use the platform declared by the function's
     * {@code Architectures} value.
     *
     * <p>Disabled by default because foreign-platform containers require host support such as binfmt_misc or
     * QEMU.
     *
     * @return whether Docker Lambda containers use the platform declared by the function's {@code Architectures} value
     */
    public boolean isHonourArchitectures() {
        return honourArchitectures;
    }

    /**
     * Returns the maximum number of idle (warm) containers kept per function.
     *
     * <p>A container released when the function already holds this many idle ones is stopped instead of
     * pooled. Unset lets Floci derive {@code max(4, availableProcessors())}; values below 1 are ignored by
     * Floci with a warning.
     *
     * @return the maximum number of idle (warm) containers kept per function, or {@link Optional#empty()} if not configured
     */
    public Optional<Integer> getWarmPoolMaxPerFunction() {
        return Optional.ofNullable(warmPoolMaxPerFunction);
    }

    /**
     * Returns the maximum number of idle (warm) containers kept across all functions.
     *
     * <p>When a release would push the total past this, the least-recently-used idle container of any
     * function is stopped first. The default keeps a stack of many functions from accumulating one warm container
     * per function touched. {@code 0} disables the bound. Busy containers are not counted; their ceiling
     * is the region concurrency limit.
     *
     * @return the maximum number of idle (warm) containers kept across all functions
     */
    public int getWarmPoolMaxTotal() {
        return warmPoolMaxTotal;
    }

    /**
     * Returns the additional Docker create flags applied to every Lambda execution container.
     *
     * @return the additional Docker create flags applied to every Lambda execution container, or {@link Optional#empty()} if not configured
     */
    public Optional<String> getDockerFlags() {
        return Optional.ofNullable(dockerFlags);
    }

    /**
     * Returns whether a {@code Layers} ARN naming another account is accepted.
     *
     * <p>When enabled, such a layer is recorded on the function without mounting its content (e.g. to attach
     * public layers such as Powertools). Off by default, because it broadens what CreateFunction and
     * UpdateFunctionConfiguration accept beyond what AWS does.
     *
     * @return whether a {@code Layers} ARN naming another account is accepted
     */
    public boolean isAcceptExternalLayerArns() {
        return acceptExternalLayerArns;
    }

    /**
     * Returns whether Floci removes the Docker Lambda containers of a previous run at startup and retries incomplete cleanup on cold starts.
     *
     * <p>Disable it when deployments share a Docker daemon and the same owner identity.
     *
     * @return whether Floci removes the Docker Lambda containers of a previous run at startup and retries incomplete cleanup on cold starts
     */
    public boolean isReconcileContainersOnStartup() {
        return reconcileContainersOnStartup;
    }

    /**
     * Returns the time, in seconds, a newly started runtime has to finish its init and request its first invocation.
     *
     * <p>Matches the 10 second Init phase AWS allows. A function whose timeout is longer waits that long instead; the function's timeout itself starts when the invocation is dispatched.
     *
     * @return the time, in seconds, a newly started runtime has to finish its init and request its first invocation
     */
    public int getInitTimeoutSeconds() {
        return initTimeoutSeconds;
    }

    /**
     * Returns the shutdown drain budget, in seconds, shared by provisioned and on-demand Lambda containers.
     *
     * <p>Values outside 1 through 300 seconds make Floci fail to start.
     *
     * @return the shutdown drain budget, in seconds, shared by provisioned and on-demand Lambda containers
     */
    public int getContainerDrainTimeoutSeconds() {
        return containerDrainTimeoutSeconds;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_SERVICES_LAMBDA_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_SERVICES_LAMBDA_EPHEMERAL", String.valueOf(ephemeral));
            container.withEnv("FLOCI_SERVICES_LAMBDA_DEFAULT_MEMORY_MB", String.valueOf(defaultMemoryMb));
            container.withEnv("FLOCI_SERVICES_LAMBDA_DEFAULT_TIMEOUT_SECONDS", String.valueOf(defaultTimeoutSeconds));
            container.withEnv("FLOCI_SERVICES_LAMBDA_DURABLE_SWEEP_ENABLED", String.valueOf(durableSweepEnabled));
            container.withEnv("FLOCI_SERVICES_LAMBDA_DURABLE_SWEEP_INTERVAL_SECONDS", String.valueOf(durableSweepIntervalSeconds));
            container.withEnv("FLOCI_SERVICES_LAMBDA_RUNTIME_API_BASE_PORT", String.valueOf(runtimeApiBasePort));
            container.withEnv("FLOCI_SERVICES_LAMBDA_RUNTIME_API_MAX_PORT", String.valueOf(getRuntimeApiMaxPort()));
            container.withEnv("FLOCI_SERVICES_LAMBDA_POLL_INTERVAL_MS", String.valueOf(pollIntervalMs));
            container.withEnv("FLOCI_SERVICES_LAMBDA_CONTAINER_IDLE_TIMEOUT_SECONDS", String.valueOf(containerIdleTimeoutSeconds));
            container.withEnv("FLOCI_SERVICES_LAMBDA_REGION_CONCURRENCY_LIMIT", String.valueOf(regionConcurrencyLimit));
            container.withEnv("FLOCI_SERVICES_LAMBDA_UNRESERVED_CONCURRENCY_MIN", String.valueOf(unreservedConcurrencyMin));
            container.withEnv("FLOCI_SERVICES_LAMBDA_ECR_BASE_URI", ecrBaseUri);
            runtimeImages.forEach((runtime, image) ->
                    container.withEnv(runtimeImageEnvVar(runtime), image));

            container.withEnv("FLOCI_SERVICES_LAMBDA_HOT_RELOAD_ENABLED", String.valueOf(hotReload.enabled()));
            if (hotReload.allowedPaths().isPresent() && !hotReload.allowedPaths().get().isEmpty()) {
                container.withEnv("FLOCI_SERVICES_LAMBDA_HOT_RELOAD_ALLOWED_PATHS", String.join(",", hotReload.allowedPaths().get()));
            }

            container.withEnv("FLOCI_SERVICES_LAMBDA_REACTIVE_S3_SYNC_ENABLED", String.valueOf(reactiveS3Sync.enabled()));
            container.withEnv("FLOCI_SERVICES_LAMBDA_REACTIVE_S3_SYNC_ASYNC", String.valueOf(reactiveS3Sync.async()));

            if (dockerNetwork != null) {
                container.withEnv("FLOCI_SERVICES_LAMBDA_DOCKER_NETWORK", dockerNetwork);
            }

            if (awsConfigPath != null && !awsConfigPath.isBlank()) {
                container.withEnv("FLOCI_SERVICES_LAMBDA_AWS_CONFIG_PATH", awsConfigPath);
            }

            if (extraHosts != null && !extraHosts.isEmpty()) {
                container.withEnv("FLOCI_SERVICES_LAMBDA_EXTRA_HOSTS", String.join(",", extraHosts));
            }

            if (containerNamePrefix != null && !containerNamePrefix.isBlank()) {
                container.withEnv("FLOCI_SERVICES_LAMBDA_CONTAINER_NAME_PREFIX", containerNamePrefix);
            }

            if (codeVolumePopulateConcurrency != null) {
                container.withEnv("FLOCI_SERVICES_LAMBDA_CODE_VOLUME_POPULATE_CONCURRENCY",
                        String.valueOf(codeVolumePopulateConcurrency));
            }

            container.withEnv("FLOCI_SERVICES_LAMBDA_ZIP_MAX_ENTRIES", String.valueOf(zipMaxEntries));
            container.withEnv("FLOCI_SERVICES_LAMBDA_ASYNC_RETRY_DELAY_SECONDS", String.valueOf(asyncRetryDelaySeconds));
            container.withEnv("FLOCI_SERVICES_LAMBDA_HONOUR_ARCHITECTURES", String.valueOf(honourArchitectures));

            if (warmPoolMaxPerFunction != null) {
                container.withEnv("FLOCI_SERVICES_LAMBDA_WARM_POOL_MAX_PER_FUNCTION", String.valueOf(warmPoolMaxPerFunction));
            }

            container.withEnv("FLOCI_SERVICES_LAMBDA_WARM_POOL_MAX_TOTAL", String.valueOf(warmPoolMaxTotal));

            if (dockerFlags != null) {
                container.withEnv("FLOCI_SERVICES_LAMBDA_DOCKER_FLAGS", dockerFlags);
            }

            container.withEnv("FLOCI_SERVICES_LAMBDA_ACCEPT_EXTERNAL_LAYER_ARNS", String.valueOf(acceptExternalLayerArns));
            container.withEnv("FLOCI_SERVICES_LAMBDA_RECONCILE_CONTAINERS_ON_STARTUP", String.valueOf(reconcileContainersOnStartup));
            container.withEnv("FLOCI_SERVICES_LAMBDA_INIT_TIMEOUT_SECONDS", String.valueOf(initTimeoutSeconds));
            container.withEnv("FLOCI_SERVICES_LAMBDA_CONTAINER_DRAIN_TIMEOUT_SECONDS", String.valueOf(containerDrainTimeoutSeconds));
        }
    }

    /**
     * Returns the env var that sets the image of the given runtime. The runtime identifier is quoted with
     * double underscores so that SmallRye binds the dotted map key ({@code python3.12} →
     * {@code FLOCI_SERVICES_LAMBDA_RUNTIME_IMAGES__PYTHON3_12__}).
     */
    private static String runtimeImageEnvVar(String runtime) {
        return "FLOCI_SERVICES_LAMBDA_RUNTIME_IMAGES__"
                + runtime.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "_") + "__";
    }

    @Override
    public void applyExposedPortsToContainer(Container<?> container) {
        if (isEnabled() && exposeRuntimePorts) {
            for (int port = runtimeApiBasePort; port <= getRuntimeApiMaxPort(); port++) {
                container.addExposedPorts(port);
            }
        }
    }

    /**
     * Configuration for hot-reload development mode.
     */
    public interface HotReload {
        /**
         * When true, the magic bucket name {@code hot-reload} triggers a bind-mount of the
         * S3Key path (a Docker-host absolute path) into the Lambda container instead of
         * extracting a ZIP. Changes on disk are visible on the next invocation without
         * re-deploying. Disabled by default — when false, {@code hot-reload} is an
         * ordinary (non-existent) bucket and returns NoSuchBucket as usual.
         *
         * @return {@code true} if hot-reload is enabled
         */
        boolean enabled();

        /**
         * Optional allow-list of absolute directories. When set, the S3Key supplied to a
         * hot-reload CreateFunction/UpdateFunctionCode must be one of these directories or inside
         * one, compared after {@code .} and {@code ..} segments are resolved. Unset = all absolute
         * paths are accepted.
         *
         * @return the list of allowed directories, or empty if unrestricted
         */
        Optional<List<String>> allowedPaths();
    }

    /**
     * Configuration for re-deploying functions when their code object in S3 changes.
     */
    public interface ReactiveS3Sync {
        /**
         * When true, uploading a new object to the S3 bucket and key a function was deployed from re-deploys that
         * function's {@code $LATEST} and drains its warm containers. When false, the object is only stored, as in
         * AWS. Enabled by default.
         *
         * @return {@code true} if reactive S3 sync is enabled
         */
        boolean enabled();

        /**
         * When true, the re-deploy runs in the background so the S3 upload returns at once; the function reports
         * {@code LastUpdateStatus=InProgress} until it finishes. When false (the default), the upload returns only
         * after the function has been re-deployed.
         *
         * @return {@code true} if the re-deploy runs asynchronously
         */
        boolean async();
    }

    @Override
    public boolean requiresDockerSocket() {
        return isEnabled();
    }

    /**
     * Builder for {@link LambdaConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, LambdaConfig> {

        private boolean ephemeral = DEFAULT_EPHEMERAL;
        private boolean exposeRuntimePorts = DEFAULT_EXPOSE_RUNTIME_PORTS;
        private int defaultMemoryMb = DEFAULT_MEMORY_MB;
        private int defaultTimeoutSeconds = DEFAULT_TIMEOUT_SECONDS;
        private boolean durableSweepEnabled = DEFAULT_DURABLE_SWEEP_ENABLED;
        private long durableSweepIntervalSeconds = DEFAULT_DURABLE_SWEEP_INTERVAL_SECONDS;
        private String dockerNetwork;
        private int runtimeApiBasePort = DEFAULT_RUNTIME_API_BASE_PORT;
        private int runtimeApiPortsCount = DEFAULT_RUNTIME_API_PORTS_COUNT;
        private int pollIntervalMs = DEFAULT_POLL_INTERVAL_MS;
        private int containerIdleTimeoutSeconds = DEFAULT_CONTAINER_IDLE_TIMEOUT_SECONDS;
        private int regionConcurrencyLimit = DEFAULT_REGION_CONCURRENCY_LIMIT;
        private int unreservedConcurrencyMin = DEFAULT_UNRESERVED_CONCURRENCY_MIN;
        private HotReload hotReload = new DefaultHotReload(false, null);
        private ReactiveS3Sync reactiveS3Sync = new DefaultReactiveS3Sync(true, false);
        private String awsConfigPath;
        private List<String> extraHosts;
        private String ecrBaseUri = DEFAULT_ECR_BASE_URI;
        private Map<String, String> runtimeImages = Map.of();
        private String containerNamePrefix;
        private Integer codeVolumePopulateConcurrency;
        private int zipMaxEntries = DEFAULT_ZIP_MAX_ENTRIES;
        private int asyncRetryDelaySeconds = DEFAULT_ASYNC_RETRY_DELAY_SECONDS;
        private boolean honourArchitectures = DEFAULT_HONOUR_ARCHITECTURES;
        private Integer warmPoolMaxPerFunction;
        private int warmPoolMaxTotal = DEFAULT_WARM_POOL_MAX_TOTAL;
        private String dockerFlags;
        private boolean acceptExternalLayerArns = DEFAULT_ACCEPT_EXTERNAL_LAYER_ARNS;
        private boolean reconcileContainersOnStartup = DEFAULT_RECONCILE_CONTAINERS_ON_STARTUP;
        private int initTimeoutSeconds = DEFAULT_INIT_TIMEOUT_SECONDS;
        private int containerDrainTimeoutSeconds = DEFAULT_CONTAINER_DRAIN_TIMEOUT_SECONDS;

        private Builder() {
            // Allow instantiation only via LambdaConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link LambdaConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(LambdaConfig instance) {
            super(instance);
            this.ephemeral = instance.isEphemeral();
            this.exposeRuntimePorts = instance.isExposeRuntimePorts();
            this.defaultMemoryMb = instance.getDefaultMemoryMb();
            this.defaultTimeoutSeconds = instance.getDefaultTimeoutSeconds();
            this.durableSweepEnabled = instance.isDurableSweepEnabled();
            this.durableSweepIntervalSeconds = instance.getDurableSweepIntervalSeconds();
            this.dockerNetwork = instance.getDockerNetwork();
            this.runtimeApiBasePort = instance.getRuntimeApiBasePort();
            this.runtimeApiPortsCount = instance.getRuntimeApiPortsCount();
            this.pollIntervalMs = instance.getPollIntervalMs();
            this.containerIdleTimeoutSeconds = instance.getContainerIdleTimeoutSeconds();
            this.regionConcurrencyLimit = instance.getRegionConcurrencyLimit();
            this.unreservedConcurrencyMin = instance.getUnreservedConcurrencyMin();
            this.hotReload = instance.getHotReload();
            this.reactiveS3Sync = instance.getReactiveS3Sync();
            this.awsConfigPath = instance.getAwsConfigPath();
            this.extraHosts = instance.getExtraHosts().orElse(null);
            this.ecrBaseUri = instance.getEcrBaseUri();
            this.runtimeImages = instance.getRuntimeImages();
            this.containerNamePrefix = instance.getContainerNamePrefix().orElse(null);
            this.codeVolumePopulateConcurrency = instance.getCodeVolumePopulateConcurrency().orElse(null);
            this.zipMaxEntries = instance.getZipMaxEntries();
            this.asyncRetryDelaySeconds = instance.getAsyncRetryDelaySeconds();
            this.honourArchitectures = instance.isHonourArchitectures();
            this.warmPoolMaxPerFunction = instance.getWarmPoolMaxPerFunction().orElse(null);
            this.warmPoolMaxTotal = instance.getWarmPoolMaxTotal();
            this.dockerFlags = instance.getDockerFlags().orElse(null);
            this.acceptExternalLayerArns = instance.isAcceptExternalLayerArns();
            this.reconcileContainersOnStartup = instance.isReconcileContainersOnStartup();
            this.initTimeoutSeconds = instance.getInitTimeoutSeconds();
            this.containerDrainTimeoutSeconds = instance.getContainerDrainTimeoutSeconds();
        }

        /**
         * Sets whether Lambda containers are removed after each invocation.
         *
         * @param ephemeral {@code true} to remove containers after each invocation (default {@value DEFAULT_EPHEMERAL})
         * @return this builder
         */
        public Builder ephemeral(boolean ephemeral) {
            this.ephemeral = ephemeral;
            return this;
        }

        /**
         * Sets whether the Lambda Runtime API ports should be exposed on the host machine.
         *
         * @param exposeRuntimePorts {@code true} to expose Runtime API ports (default {@value DEFAULT_EXPOSE_RUNTIME_PORTS})
         * @return this builder
         */
        public Builder exposeRuntimePorts(boolean exposeRuntimePorts) {
            this.exposeRuntimePorts = exposeRuntimePorts;
            return this;
        }

        /**
         * Sets the default memory size for Lambda functions in megabytes.
         *
         * @param defaultMemoryMb memory in MB (default {@value DEFAULT_MEMORY_MB})
         * @return this builder
         */
        public Builder defaultMemoryMb(int defaultMemoryMb) {
            this.defaultMemoryMb = defaultMemoryMb;
            return this;
        }

        /**
         * Sets the default timeout for Lambda function invocations in seconds.
         *
         * @param defaultTimeoutSeconds timeout in seconds (default {@value DEFAULT_TIMEOUT_SECONDS})
         * @return this builder
         */
        public Builder defaultTimeoutSeconds(int defaultTimeoutSeconds) {
            this.defaultTimeoutSeconds = defaultTimeoutSeconds;
            return this;
        }

        /**
         * Sets whether the background sweep that fires durable execution timers runs.
         *
         * <p>These timers are waits, step retries, execution timeouts and retention expiry of durable
         * functions. When off, timers are recorded but never fire.
         *
         * @param durableSweepEnabled {@code true} to run the durable execution timer sweep (default {@value DEFAULT_DURABLE_SWEEP_ENABLED})
         * @return this builder
         */
        public Builder durableSweepEnabled(boolean durableSweepEnabled) {
            this.durableSweepEnabled = durableSweepEnabled;
            return this;
        }

        /**
         * Sets how often, in seconds, the durable execution timer sweep runs.
         *
         * <p>Durable waits are whole seconds, so the default of one second bounds their lateness.
         *
         * @param durableSweepIntervalSeconds the durable sweep interval in seconds (default {@value DEFAULT_DURABLE_SWEEP_INTERVAL_SECONDS})
         * @return this builder
         */
        public Builder durableSweepIntervalSeconds(long durableSweepIntervalSeconds) {
            this.durableSweepIntervalSeconds = durableSweepIntervalSeconds;
            return this;
        }

        /**
         * Sets the Docker network that Lambda containers should join.
         *
         * @param dockerNetwork the network name, or {@code null} to use default network
         * @return this builder
         */
        public Builder dockerNetwork(String dockerNetwork) {
            this.dockerNetwork = dockerNetwork;
            return this;
        }

        /**
         * Sets the port range for the Lambda Runtime API.
         *
         * <p>Floci reserves 12000-12499 for this pool; stay within that range unless the
         * Floci image in use has been configured with a different pool.
         *
         * @param basePort the base port (default {@value DEFAULT_RUNTIME_API_BASE_PORT})
         * @param amount   the amount of ports (default {@value DEFAULT_RUNTIME_API_PORTS_COUNT})
         * @return this builder
         */
        public Builder runtimeApiPortRange(int basePort, int amount) {
            this.runtimeApiBasePort = basePort;
            this.runtimeApiPortsCount = amount;
            return this;
        }

        /**
         * Sets the poll interval in milliseconds for Lambda container status checks.
         *
         * @param pollIntervalMs interval in milliseconds (default {@value DEFAULT_POLL_INTERVAL_MS})
         * @return this builder
         */
        public Builder pollIntervalMs(int pollIntervalMs) {
            this.pollIntervalMs = pollIntervalMs;
            return this;
        }

        /**
         * Sets the idle timeout in seconds after which unused Lambda containers are cleaned up.
         *
         * @param containerIdleTimeoutSeconds timeout in seconds (default {@value DEFAULT_CONTAINER_IDLE_TIMEOUT_SECONDS})
         * @return this builder
         */
        public Builder containerIdleTimeoutSeconds(int containerIdleTimeoutSeconds) {
            this.containerIdleTimeoutSeconds = containerIdleTimeoutSeconds;
            return this;
        }

        /**
         * Sets the per-region concurrent executions ceiling. AWS Lambda's account-level
         * concurrency is per-region (default 1000); Floci mirrors that semantics.
         *
         * @param regionConcurrencyLimit the concurrency limit (default {@value DEFAULT_REGION_CONCURRENCY_LIMIT})
         * @return this builder
         */
        public Builder regionConcurrencyLimit(int regionConcurrencyLimit) {
            this.regionConcurrencyLimit = regionConcurrencyLimit;
            return this;
        }

        /**
         * Sets the minimum unreserved concurrency that must remain after
         * {@code PutFunctionConcurrency}. Puts that would leave less than this are rejected.
         *
         * @param unreservedConcurrencyMin the minimum (default {@value DEFAULT_UNRESERVED_CONCURRENCY_MIN})
         * @return this builder
         */
        public Builder unreservedConcurrencyMin(int unreservedConcurrencyMin) {
            this.unreservedConcurrencyMin = unreservedConcurrencyMin;
            return this;
        }

        /**
         * Sets the hot-reload configuration for development workflows.
         *
         * @param enabled whether hot-reload is enabled
         * @return this builder
         */
        public Builder hotReload(boolean enabled) {
            this.hotReload = new DefaultHotReload(enabled, null);
            return this;
        }

        /**
         * Sets the hot-reload configuration with allowed paths.
         *
         * @param enabled whether hot-reload is enabled
         * @param allowedPaths optional list of allowed directories (the S3Key must be one of them or inside one)
         * @return this builder
         */
        public Builder hotReload(boolean enabled, List<String> allowedPaths) {
            this.hotReload = new DefaultHotReload(enabled, allowedPaths);
            return this;
        }

        /**
         * Sets whether uploading a new object to the S3 bucket and key a function was deployed from re-deploys that
         * function, and whether that re-deploy runs in the background (see {@link ReactiveS3Sync}).
         *
         * @param enabled whether reactive S3 sync is enabled (default {@code true})
         * @param async whether the re-deploy runs in the background so the S3 upload returns at once
         *              (default {@code false})
         * @return this builder
         */
        public Builder reactiveS3Sync(boolean enabled, boolean async) {
            this.reactiveS3Sync = new DefaultReactiveS3Sync(enabled, async);
            return this;
        }

        /**
         * Sets the host path to bind-mount (read-only) into Lambda containers at
         * {@code /opt/aws-config}. When set, no AWS credential env vars are injected;
         * instead {@code AWS_SHARED_CREDENTIALS_FILE} and {@code AWS_CONFIG_FILE} are
         * pointed at the mounted files, ensuring SDK discovery works regardless of
         * container HOME. When absent, a function whose execution role exists in Floci
         * receives temporary credentials for that role. Functions with an unknown role
         * retain the compatibility fallback to Floci's own AWS credential environment
         * or {@code test/test/test}. Blank values are treated as absent.
         *
         * @param awsConfigPath the host path, or {@code null} / blank to unset
         * @return this builder
         */
        public Builder awsConfigPath(String awsConfigPath) {
            this.awsConfigPath = awsConfigPath;
            return this;
        }

        /**
         * Sets extra {@code /etc/hosts} entries added to every Lambda container.
         *
         * @param extraHosts "hostname:ip" pairs, where ip may be the literal
         *                   {@code host-gateway} to map to the Docker host, or {@code null}
         *                   to unset (default: none)
         * @return this builder
         */
        public Builder extraHosts(List<String> extraHosts) {
            this.extraHosts = extraHosts == null ? null : List.copyOf(extraHosts);
            return this;
        }

        /**
         * Sets the registry host (optionally with a path prefix) that Lambda runtime images are pulled
         * from, e.g. {@code public.ecr.aws} produces {@code public.ecr.aws/lambda/python:3.12}. Point
         * it at a private mirror to avoid depending on ECR Public.
         *
         * @param ecrBaseUri the ECR base URI (default {@value DEFAULT_ECR_BASE_URI})
         * @return this builder
         */
        public Builder ecrBaseUri(String ecrBaseUri) {
            this.ecrBaseUri = ecrBaseUri;
            return this;
        }

        /**
         * Sets full image references that override the default image of individual runtimes, keyed by
         * Lambda runtime identifier, e.g. {@code Map.of("python3.12",
         * "public.ecr.aws/lambda/python:3.12@sha256:<digest>")} to pin a runtime to a digest.
         *
         * <p>A key of the form {@code <runtime>.<os>.<arch>} (e.g. {@code python3.12.linux.arm64}) overrides the
         * image only for that Docker platform, and takes precedence over the runtime-wide key when Floci launches
         * the runtime for that platform.
         *
         * <p>Runtimes without an entry keep the image derived from the {@link #ecrBaseUri(String) ECR base
         * URI}. The overrides apply to zip-based functions only; image-package functions are unaffected.
         *
         * @param runtimeImages the per-runtime image overrides, or {@code null} to clear them (default: none)
         * @return this builder
         */
        public Builder runtimeImages(Map<String, String> runtimeImages) {
            this.runtimeImages = runtimeImages == null ? Map.of() : Map.copyOf(runtimeImages);
            return this;
        }

        /**
         * Sets the base name prefix for the containers and code volumes Lambda spawns,
         * replacing the default {@code floci} (e.g. prefix {@code acme} names containers
         * {@code acme-<function>-<id>} and code volumes {@code acme-code-<function>-<hash>}).
         * Must be a valid Docker name segment ({@code [A-Za-z0-9][A-Za-z0-9_.-]*}); invalid
         * values are ignored with a warning. Unset or blank falls back to {@code floci}.
         *
         * @param containerNamePrefix the container name prefix, or {@code null} / blank to unset
         * @return this builder
         */
        public Builder containerNamePrefix(String containerNamePrefix) {
            this.containerNamePrefix = containerNamePrefix;
            return this;
        }

        /**
         * Sets the maximum number of concurrent first-time code-volume populates.
         *
         * <p>Populating streams a large function's unpacked code into a helper container, so
         * a burst of them can overwhelm the Docker daemon; this caps how many run at once.
         * Unset lets Floci derive {@code max(2, availableProcessors() / 2)} from its view of
         * the cgroup CPU quota, which collapses the cap to 2 on a CPU-constrained container.
         * Values below 1 are ignored by Floci with a warning.
         *
         * @param codeVolumePopulateConcurrency the concurrency cap, or {@code null} to unset (default: derived)
         * @return this builder
         */
        public Builder codeVolumePopulateConcurrency(Integer codeVolumePopulateConcurrency) {
            this.codeVolumePopulateConcurrency = codeVolumePopulateConcurrency;
            return this;
        }

        /**
         * Sets the maximum number of entries accepted in a Lambda ZIP archive.
         *
         * @param zipMaxEntries the maximum number of entries accepted in a Lambda ZIP archive (default {@value DEFAULT_ZIP_MAX_ENTRIES})
         * @return this builder
         */
        public Builder zipMaxEntries(int zipMaxEntries) {
            this.zipMaxEntries = zipMaxEntries;
            return this;
        }

        /**
         * Sets the number of seconds before the first retry of a failed asynchronous invocation.
         *
         * <p>Retry n waits n times this, so the default matches AWS: one minute, then two. Zero retries back
         * to back.
         *
         * @param asyncRetryDelaySeconds the number of seconds before the first retry of a failed asynchronous invocation (default {@value DEFAULT_ASYNC_RETRY_DELAY_SECONDS})
         * @return this builder
         */
        public Builder asyncRetryDelaySeconds(int asyncRetryDelaySeconds) {
            this.asyncRetryDelaySeconds = asyncRetryDelaySeconds;
            return this;
        }

        /**
         * Sets whether Docker Lambda containers use the platform declared by the function's
         * {@code Architectures} value.
         *
         * <p>Disabled by default because foreign-platform containers require host support such as binfmt_misc
         * or QEMU.
         *
         * @param honourArchitectures whether Docker Lambda containers use the platform declared by the function's {@code Architectures} value (default {@value DEFAULT_HONOUR_ARCHITECTURES})
         * @return this builder
         */
        public Builder honourArchitectures(boolean honourArchitectures) {
            this.honourArchitectures = honourArchitectures;
            return this;
        }

        /**
         * Sets the maximum number of idle (warm) containers kept per function.
         *
         * <p>A container released when the function already holds this many idle ones is stopped instead of
         * pooled. Unset lets Floci derive {@code max(4, availableProcessors())}; values below 1 are ignored
         * by Floci with a warning.
         *
         * @param warmPoolMaxPerFunction the maximum number of idle (warm) containers kept per function, or {@code null} to use Floci's default
         * @return this builder
         */
        public Builder warmPoolMaxPerFunction(Integer warmPoolMaxPerFunction) {
            this.warmPoolMaxPerFunction = warmPoolMaxPerFunction;
            return this;
        }

        /**
         * Sets the maximum number of idle (warm) containers kept across all functions.
         *
         * <p>When a release would push the total past this, the least-recently-used idle container of any
         * function is stopped first. The default keeps a stack of many functions from accumulating one warm
         * container per function touched. {@code 0} disables the bound. Busy containers are not counted; their
         * ceiling is the region concurrency limit.
         *
         * @param warmPoolMaxTotal the maximum number of idle (warm) containers kept across all functions (default {@value DEFAULT_WARM_POOL_MAX_TOTAL})
         * @return this builder
         */
        public Builder warmPoolMaxTotal(int warmPoolMaxTotal) {
            this.warmPoolMaxTotal = warmPoolMaxTotal;
            return this;
        }

        /**
         * Sets the additional Docker create flags applied to every Lambda execution container.
         *
         * @param dockerFlags the additional Docker create flags applied to every Lambda execution container, or {@code null} to use Floci's default
         * @return this builder
         */
        public Builder dockerFlags(String dockerFlags) {
            this.dockerFlags = dockerFlags;
            return this;
        }

        /**
         * Sets whether a {@code Layers} ARN naming another account is accepted.
         *
         * <p>When enabled, such a layer is recorded on the function without mounting its content (e.g. to
         * attach public layers such as Powertools). Off by default, because it broadens what CreateFunction
         * and UpdateFunctionConfiguration accept beyond what AWS does.
         *
         * @param acceptExternalLayerArns whether a {@code Layers} ARN naming another account is accepted (default {@value DEFAULT_ACCEPT_EXTERNAL_LAYER_ARNS})
         * @return this builder
         */
        public Builder acceptExternalLayerArns(boolean acceptExternalLayerArns) {
            this.acceptExternalLayerArns = acceptExternalLayerArns;
            return this;
        }

        /**
         * Sets whether Floci removes the Docker Lambda containers of a previous run at startup and retries incomplete cleanup on cold starts.
         *
         * <p>Disable it when deployments share a Docker daemon and the same owner identity.
         *
         * @param reconcileContainersOnStartup whether Floci removes the Docker Lambda containers of a previous run at startup and retries incomplete cleanup on cold starts (default {@value DEFAULT_RECONCILE_CONTAINERS_ON_STARTUP})
         * @return this builder
         */
        public Builder reconcileContainersOnStartup(boolean reconcileContainersOnStartup) {
            this.reconcileContainersOnStartup = reconcileContainersOnStartup;
            return this;
        }

        /**
         * Sets the time, in seconds, a newly started runtime has to finish its init and request its first invocation.
         *
         * <p>Matches the 10 second Init phase AWS allows. A function whose timeout is longer waits that long instead; the function's timeout itself starts when the invocation is dispatched.
         *
         * @param initTimeoutSeconds the time, in seconds, a newly started runtime has to finish its init and request its first invocation (default {@value DEFAULT_INIT_TIMEOUT_SECONDS})
         * @return this builder
         */
        public Builder initTimeoutSeconds(int initTimeoutSeconds) {
            this.initTimeoutSeconds = initTimeoutSeconds;
            return this;
        }

        /**
         * Sets the shutdown drain budget, in seconds, shared by provisioned and on-demand Lambda containers.
         *
         * <p>Values outside 1 through 300 seconds make Floci fail to start.
         *
         * @param containerDrainTimeoutSeconds the shutdown drain budget, in seconds, shared by provisioned and on-demand Lambda containers (default {@value DEFAULT_CONTAINER_DRAIN_TIMEOUT_SECONDS})
         * @return this builder
         */
        public Builder containerDrainTimeoutSeconds(int containerDrainTimeoutSeconds) {
            this.containerDrainTimeoutSeconds = containerDrainTimeoutSeconds;
            return this;
        }

        /**
         * Creates an immutable {@link LambdaConfig} from this builder.
         *
         * @return the Lambda configuration
         */
        @Override
        public LambdaConfig build() {
            return new LambdaConfig(this);
        }
    }

    /**
     * Default implementation of {@link HotReload}.
     */
    private record DefaultHotReload(boolean enabled, List<String> allowedPathsList) implements HotReload {
        @Override
        public Optional<List<String>> allowedPaths() {
            return Optional.ofNullable(allowedPathsList);
        }
    }

    /**
     * Default implementation of {@link ReactiveS3Sync}.
     */
    private record DefaultReactiveS3Sync(boolean enabled, boolean async) implements ReactiveS3Sync {
    }
}
