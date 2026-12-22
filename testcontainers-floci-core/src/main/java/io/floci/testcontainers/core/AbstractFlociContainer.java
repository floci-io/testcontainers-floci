package io.floci.testcontainers.core;

import com.github.dockerjava.api.command.CreateContainerCmd;
import com.github.dockerjava.api.command.InspectContainerResponse;
import com.github.dockerjava.api.command.InspectVolumeResponse;
import com.github.dockerjava.api.exception.NotFoundException;
import com.github.dockerjava.api.model.Bind;
import com.github.dockerjava.api.model.Container;
import com.github.dockerjava.api.model.HostConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.BindMode;
import org.testcontainers.containers.ContainerLaunchException;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.SelinuxContext;
import org.testcontainers.core.CreateContainerCmdModifier;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.ResourceReaper;
import org.testcontainers.utility.TestcontainersConfiguration;

import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.security.cert.CertificateException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Base class of the Testcontainers modules for the Floci cloud emulators (e.g. Floci Azure).
 *
 * <p>Holds everything that does not depend on the emulated cloud provider:
 * <ul>
 *     <li>the registry of service configurations (see {@link #registerServiceConfig(AbstractServiceConfig)})
 *     and the wiring of their environment variables, exposed ports and file mounts into the container,</li>
 *     <li>{@link #disableAllServices()},</li>
 *     <li>mounting the host Docker socket only while an enabled service needs it, with an explicit
 *     {@link #withDockerSocket(boolean)} override, and lifting SELinux label separation for the container while
 *     it is mounted, so the emulator can use the socket on SELinux hosts (e.g. Podman machines),</li>
 *     <li>the log level, a dedicated Docker network and a graceful shutdown,</li>
 *     <li>a resource namespace per start, which the emulator puts on every container and volume it creates
 *     (label {@code floci_namespace}), so they are removed on {@link #stop()} and by Ryuk when the JVM dies,</li>
 *     <li>its {@link ControlPlane}: waiting until the emulator is ready and resetting its state via {@link #reset()},
 *     on the {@code /_floci} contract or, for an image that predates it, on the cloud's legacy paths.</li>
 * </ul>
 *
 * <p>Subclasses pass the {@link CloudDescriptor} of their emulator to the constructor, register one
 * {@link ServiceConfigRef} per service via {@link #registerServiceConfig(AbstractServiceConfig)} (typically in field
 * initializers), optionally replace the default wait strategy and finally call {@link #applyAllConfigs()} at the end
 * of their constructor.
 *
 * @param <SELF> the concrete container type, used to support a fluent, self-typed API
 */
public abstract class AbstractFlociContainer<SELF extends AbstractFlociContainer<SELF>> extends GenericContainer<SELF> {

    private static final Logger logger = LoggerFactory.getLogger(AbstractFlociContainer.class);

    private static final String DOCKER_SOCKET_PATH = "/var/run/docker.sock";
    private static final String SECURITY_OPT_LABEL_DISABLE = "label=disable";
    private static final int STOP_TIMEOUT_SECONDS = 30;
    private static final Level DEFAULT_LOG_LEVEL = Level.WARN;
    private static final Duration DEFAULT_STARTUP_TIMEOUT = Duration.ofSeconds(60);
    private static final String NAMESPACE_LABEL = "floci_namespace";
    private static final String NAMESPACE_PREFIX = "tc-";

    private final EnvironmentAliases.Overrides environmentOverrides = new EnvironmentAliases.Overrides();
    private String dedicatedNetworkName;
    private Network dedicatedNetwork;

    private final CloudDescriptor descriptor;
    private final ControlPlane controlPlane;
    private final List<ServiceConfigRef<?>> serviceConfigs = new ArrayList<>();

    // explicit override from withDockerSocket(), which takes full precedence over auto-detection
    private Boolean dockerSocketOverride;

    // moved to the end of the create command modifiers in configure(), see disableSelinuxLabelsIfDockerSocketIsMounted()
    private final CreateContainerCmdModifier selinuxLabelModifier = cmd -> {
        disableSelinuxLabelsIfDockerSocketIsMounted(cmd);
        return cmd;
    };

    // the namespace generated for the current start; a caller-set namespace is never replaced
    private String generatedResourceNamespace;

    /**
     * Creates a new Floci container. Applies the descriptor's {@linkplain CloudDescriptor#getDefaultEnv() default
     * environment} first, sets the log level to {@link Level#WARN} and waits for HTTP {@code 200} on the health
     * path of the emulator's control plane (see {@link #controlPlaneWaitStrategy(ControlPlane.Readiness)}).
     *
     * @param dockerImageName the Docker image to start, which must be compatible with
     *                        {@link CloudDescriptor#getImage()}
     * @param descriptor      the description of the emulator
     */
    protected AbstractFlociContainer(DockerImageName dockerImageName, CloudDescriptor descriptor) {
        super(dockerImageName);
        dockerImageName.assertCompatibleWith(DockerImageName.parse(descriptor.getImage()));

        this.descriptor = descriptor;
        // Plain HTTP keeps working on the emulator port while TLS is enabled, and needs no trusted certificate
        this.controlPlane = new ControlPlane(descriptor,
                () -> String.format("http://%s:%d", getHost(), getMappedPort(descriptor.getPort())));

        descriptor.getDefaultEnv().forEach(this::applyGeneratedEnvironment);
        withLogLevel(DEFAULT_LOG_LEVEL);
        waitingFor(controlPlaneWaitStrategy(ControlPlane.Readiness.initReady())
                .withStartupTimeout(DEFAULT_STARTUP_TIMEOUT));
    }

    /**
     * Sets an explicit environment value. An alias and its canonical name are one setting; the last explicit call
     * wins over generated configuration in either order. In a map containing both names, the canonical value wins.
     *
     * @param key the environment variable
     * @param value its value
     * @return this container
     */
    @Override
    public SELF withEnv(String key, String value) {
        String canonical = EnvironmentAliases.canonical(key);
        String legacy = EnvironmentAliases.legacy(canonical);
        if (dedicatedNetworkName != null && canonical.equals(EnvironmentAliases.canonical(descriptor.getNetworkEnvVar()))
                && !Objects.equals(dedicatedNetworkName, value)) {
            throw new IllegalArgumentException("Docker network setting conflicts with the selected dedicated network");
        }
        if (legacy == null) {
            return super.withEnv(key, value);
        }
        environmentOverrides.explicit(getEnvMap(), canonical, value);
        super.withEnv(canonical, value);
        super.withEnv(legacy, value);
        environmentOverrides.remember(getEnvMap(), canonical);
        return self();
    }

    /**
     * Applies explicit environment values, preferring a canonical spelling when both are present.
     *
     * @param environment the caller's environment
     * @return this container
     */
    @Override
    public SELF withEnv(Map<String, String> environment) {
        Map<String, String> snapshot = new HashMap<>(environment);
        snapshot.forEach((key, value) -> {
            String canonical = EnvironmentAliases.canonical(key);
            if (key.equals(canonical) || !snapshot.containsKey(canonical)) {
                withEnv(key, value);
            }
        });
        return self();
    }

    final void applyGeneratedEnvironment(String key, String value) {
        String canonical = EnvironmentAliases.canonical(key);
        String legacy = EnvironmentAliases.legacy(canonical);
        String effective = environmentOverrides.generated(getEnvMap(), canonical, value);
        if (effective == null) {
            getEnvMap().remove(canonical);
            if (legacy != null) {
                getEnvMap().remove(legacy);
            }
        } else {
            super.withEnv(canonical, effective);
            if (legacy != null) {
                super.withEnv(legacy, effective);
            }
        }
        environmentOverrides.remember(getEnvMap(), canonical);
    }

    /**
     * Creates a wait strategy for this container's control plane. It polls the contract health path
     * ({@code /_floci/health}); a {@code 404} there marks an image that predates the contract, and the container then
     * uses its cloud's {@linkplain CloudDescriptor#getLegacyControlPlanePaths() legacy paths} until it stops. It then
     * waits for {@code readiness}, e.g. {@link ControlPlane.Readiness#initReady()} to also wait for the startup
     * hooks.
     *
     * @param readiness what the container waits for
     * @return the wait strategy, with the Testcontainers default startup timeout
     */
    protected final ControlPlaneWaitStrategy controlPlaneWaitStrategy(ControlPlane.Readiness readiness) {
        return new ControlPlaneWaitStrategy(controlPlane, readiness);
    }

    /**
     * Registers a service configuration, so that it takes part in {@link #applyAllConfigs()},
     * {@link #disableAllServices()} and the Docker socket auto-detection.
     *
     * @param initialConfig the initial (usually default) configuration of the service
     * @param <C>           the service configuration type
     * @return a reference holding the current configuration of the service
     */
    protected final <C extends AbstractServiceConfig<?>> ServiceConfigRef<C> registerServiceConfig(C initialConfig) {
        ServiceConfigRef<C> ref = new ServiceConfigRef<>(initialConfig);
        serviceConfigs.add(ref);
        return ref;
    }

    /**
     * Replaces the configuration held by {@code ref} with a copy modified by {@code configurer}, and applies the
     * new configuration to the container (exposed ports, environment variables and file mounts).
     *
     * @param ref        the reference of the service configuration to update
     * @param configurer a consumer that receives a builder pre-populated with the current configuration
     * @param <C>        the service configuration type
     * @param <B>        the builder type of the service configuration
     * @return this container instance
     */
    protected final <C extends AbstractServiceConfig<B>, B extends AbstractServiceConfigBuilder<B, C>> SELF updateServiceConfig(
            ServiceConfigRef<C> ref, Consumer<B> configurer) {
        B builder = ref.get().toBuilder();
        configurer.accept(builder);
        ref.set(builder.build());

        configureExposedPorts();
        ref.get().applyEnvVarsToContainer(this);
        ref.get().applyFileMountsToContainer(this);
        return self();
    }

    /**
     * Applies all configurations (global ones via {@link #applyGlobalEnvVars()} and all registered service
     * configurations) to the container. Subclasses call this at the end of their constructor; it is also called
     * by {@link #disableAllServices()}.
     */
    protected final void applyAllConfigs() {
        configureExposedPorts();
        configureEnvVars();
        configureFileMounts();
    }

    /**
     * Hook for subclasses to apply the environment variables of their cross-cutting (non-service)
     * configurations, e.g. TLS. Called by {@link #applyAllConfigs()} before the service configurations are
     * applied. Does nothing by default.
     */
    protected void applyGlobalEnvVars() {
    }

    /**
     * Finalizes container configuration right before creation, once every {@code with*Config(...)} call
     * the caller is going to make has already happened. Used to conditionally mount the Docker socket,
     * since that decision depends on the final state of all service configurations rather than any single
     * one of them.
     */
    @Override
    protected void configure() {
        validateDedicatedNetwork();
        super.configure();

        Optional<Bind> dockerSocketBinding = findDockerSocketBinding();
        if (shouldBindDockerSocket()) {
            if (dockerSocketBinding.isEmpty()) {
                // Allow creation of child container instances (e.g. for database or Kubernetes services).
                // No SELinux relabel (":z"): it is refused on rootless Podman, and on rootful Podman it only
                // relabels the docker.sock symlink, not the socket. Label separation is disabled instead, see
                // disableSelinuxLabelsIfDockerSocketIsMounted().
                addFileSystemBind(DockerClientFactory.instance().getRemoteDockerUnixSocketPath(), DOCKER_SOCKET_PATH,
                        BindMode.READ_WRITE, SelinuxContext.NONE);
            }
        } else {
            dockerSocketBinding.ifPresent(bind -> getBinds().remove(bind));

            if (isDockerSocketRequiredByServices()) {
                logger.warn("There are services requiring a Docker socket, but the Floci container is configured to not mount it. This may cause failures in those services.");
            }
        }

        // Run last, so that a caller's modifier replacing the security options cannot drop "label=disable"
        getCreateContainerCmdModifiers().remove(selinuxLabelModifier);
        getCreateContainerCmdModifiers().add(selinuxLabelModifier);
    }

    /**
     * Prepares the resource namespace before the container is created: unless the caller set one or the container
     * is reused, a new namespace is generated for every start and registered with Ryuk, so that the containers and
     * volumes the emulator creates are removed even if the JVM dies.
     */
    @Override
    protected void doStart() {
        controlPlane.forget();
        prepareResourceNamespace();
        super.doStart();
    }

    /**
     * With TLS enabled, also waits until the emulator port completes a TLS handshake. floci-az and floci-gcp answer
     * plain-HTTP health before their HTTPS backend is up (floci-oci already waits for both), so
     * an HTTPS call made right after start could otherwise be cut off mid-handshake.
     */
    @Override
    protected void containerIsStarted(InspectContainerResponse containerInfo) {
        super.containerIsStarted(containerInfo);
        if (isTlsEnabled()) {
            awaitHttpsHandshake(DEFAULT_STARTUP_TIMEOUT);
        }
    }

    /**
     * Returns whether TLS is enabled, decided from the container's final environment ({@code <prefix>TLS_ENABLED}
     * set to {@code true}): set by the cloud's TLS configuration, or directly via {@link #withEnv(String, String)}.
     *
     * @return {@code true} if TLS is enabled
     */
    protected final boolean isTlsEnabled() {
        return "true".equalsIgnoreCase(getEnvMap().get(descriptor.getEnvPrefix() + "TLS_ENABLED"));
    }

    private void awaitHttpsHandshake(Duration timeout) {
        String host = getHost();
        int port = getMappedPort(descriptor.getPort());
        long deadline = System.nanoTime() + timeout.toNanos();
        IOException last = null;
        while (System.nanoTime() < deadline) {
            try {
                if (completesTlsHandshake(host, port)) {
                    return;
                }
            } catch (IOException e) {
                last = e;
            }
            try {
                Thread.sleep(250);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new ContainerLaunchException("Interrupted while waiting for HTTPS on " + host + ":" + port, e);
            }
        }
        throw new ContainerLaunchException("HTTPS on " + host + ":" + port + " did not complete a TLS handshake within "
                + timeout, last);
    }

    /**
     * Probes whether the HTTPS listener is up, with the JVM's default trust. The emulator's certificate is usually not
     * trusted by the JVM, so a handshake that fails on validating the certificate also counts: the server has then
     * already answered with its certificate. Any other failure (connection refused, reset or cut off mid-handshake)
     * means the listener is not up yet.
     */
    static boolean completesTlsHandshake(String host, int port) throws IOException {
        try (SSLSocket socket = (SSLSocket) SSLSocketFactory.getDefault().createSocket()) {
            socket.connect(new InetSocketAddress(host, port), 5_000);
            socket.setSoTimeout(5_000);
            socket.startHandshake();
            return true;
        } catch (SSLHandshakeException e) {
            for (Throwable cause = e; cause != null; cause = cause.getCause()) {
                if (cause instanceof CertificateException) {
                    return true;
                }
            }
            throw e;
        }
    }

    private void prepareResourceNamespace() {
        String envVar = descriptor.getResourceNamespaceEnvVar();
        String current = getEnvMap().get(envVar);
        boolean callerSet = current != null && !current.equals(generatedResourceNamespace);

        if (isReusable()) {
            // A generated namespace would change the container hash and prevent reuse; reused siblings must also
            // survive the JVM, so nothing is registered with Ryuk.
            if (!callerSet && current != null) {
                getEnvMap().remove(envVar);
            }
            generatedResourceNamespace = null;
            return;
        }

        if (!callerSet) {
            generatedResourceNamespace = NAMESPACE_PREFIX + uniqueShortId();
            withEnv(envVar, generatedResourceNamespace);
        }
        // Register before the emulator can create siblings
        ResourceReaper.instance().registerLabelsFilterForCleanup(Map.of(NAMESPACE_LABEL, getResourceNamespace()));
    }

    /**
     * Stops the emulator gracefully (so it can tear down what it created), removes the container and then every
     * container and volume left behind with this container's {@code floci_namespace} label. Failures of the
     * sibling cleanup are logged and never fail the stop. Reused containers keep their siblings.
     */
    @Override
    public void stop() {
        String namespace = getContainerId() != null && !isReusable() ? getResourceNamespace() : null;
        beforeStop();
        stopGracefully();
        super.stop();
        try {
            if (namespace != null) {
                removeSiblingResources(namespace);
            }
        } finally {
            afterStop();
        }
    }

    /**
     * Hook for subclasses, called by {@link #stop()} while the emulator may still be running, before it is stopped.
     * Does nothing by default.
     */
    protected void beforeStop() {
    }

    /**
     * Hook for subclasses, called by {@link #stop()} after the container and its siblings have been removed, even
     * if the removal failed. Does nothing by default.
     */
    protected void afterStop() {
    }

    private void removeSiblingResources(String namespace) {
        try {
            for (Container container : dockerClient.listContainersCmd()
                    .withShowAll(true)
                    .withLabelFilter(Map.of(NAMESPACE_LABEL, namespace))
                    .exec()) {
                try {
                    dockerClient.removeContainerCmd(container.getId()).withForce(true).withRemoveVolumes(true).exec();
                } catch (NotFoundException ignored) {
                    // The emulator's shutdown or Ryuk may have already removed this container.
                } catch (RuntimeException e) {
                    logger.warn("Failed to remove Floci sibling container {}", container.getId(), e);
                }
            }
            // Docker's container removal only deletes anonymous volumes, so named volumes need a separate pass.
            for (InspectVolumeResponse volume : dockerClient.listVolumesCmd()
                    .withFilter("label", List.of(NAMESPACE_LABEL + "=" + namespace))
                    .exec().getVolumes()) {
                try {
                    dockerClient.removeVolumeCmd(volume.getName()).exec();
                } catch (NotFoundException ignored) {
                    // Container removal or Ryuk may have already removed this volume.
                } catch (RuntimeException e) {
                    logger.warn("Failed to remove Floci sibling volume {}", volume.getName(), e);
                }
            }
        } catch (RuntimeException e) {
            logger.warn("Failed to remove the containers and volumes of Floci namespace {}", namespace, e);
        }
    }

    /**
     * Returns whether this container is reused across test runs (reuse requested and enabled by the environment).
     *
     * @return {@code true} if the container is reused
     */
    protected boolean isReusable() {
        return isShouldBeReused() && TestcontainersConfiguration.getInstance().environmentSupportsReuse();
    }

    private void stopGracefully() {
        if (!isRunning()) {
            return;
        }

        try {
            dockerClient.stopContainerCmd(getContainerId())
                    .withTimeout(STOP_TIMEOUT_SECONDS)
                    .exec();
        } catch (RuntimeException e) {
            logger.warn("Failed to stop Floci gracefully; forcing container removal", e);
        }
    }

    /**
     * Returns the description of the emulator this container runs.
     *
     * @return the cloud descriptor
     */
    public CloudDescriptor getDescriptor() {
        return descriptor;
    }

    /**
     * Returns the control plane of the running emulator: which paths it answers on (the {@code /_floci} contract or
     * its cloud's legacy paths), state reset and the TLS certificate.
     *
     * @return the control plane
     */
    public ControlPlane getControlPlane() {
        return controlPlane;
    }

    /**
     * Returns the port the emulator serves its API on inside the container.
     *
     * @return the container port of the emulator
     */
    public int getPort() {
        return descriptor.getPort();
    }

    /**
     * Returns the endpoint URL for connecting to the emulator (e.g. {@code http://localhost:32781}).
     *
     * @return the endpoint URL
     */
    public String getEndpoint() {
        return String.format("http://%s:%d", getHost(), getMappedPort(descriptor.getPort()));
    }

    /**
     * Returns the namespace the emulator puts into the names and the {@code floci_namespace} label of every
     * container and volume it creates.
     *
     * <p>Unless set explicitly via the descriptor's
     * {@linkplain CloudDescriptor#getResourceNamespaceEnvVar() environment variable}, a new namespace
     * ({@code tc-} plus 8 hex characters) is generated on every start, so this returns {@code null} before the first
     * start. Reused containers get no generated namespace.
     *
     * @return the resource namespace, or {@code null} if none is set
     */
    public String getResourceNamespace() {
        return getEnvMap().get(descriptor.getResourceNamespaceEnvVar());
    }

    /**
     * Resets the state of the running emulator by sending {@code POST} to its control plane's reset path
     * ({@code /_floci/state/reset}, or the cloud's legacy path on an image that predates the contract): every
     * resource created so far is removed.
     *
     * @throws IllegalStateException if the container is not running or the emulator does not answer with a
     *                               {@code 2xx} status
     */
    public void reset() {
        if (!isRunning()) {
            throw new IllegalStateException("Cannot reset Floci: the container is not running");
        }
        controlPlane.reset();
    }

    /**
     * Sets the log level for this Floci instance. Defaults to {@link Level#WARN}.
     *
     * @param logLevel the log level
     * @return this container instance
     */
    public SELF withLogLevel(Level logLevel) {
        return withEnv(descriptor.getLogLevelEnvVar(), logLevel.toString());
    }

    /**
     * Returns the log level configured for this Floci instance. Defaults to {@link Level#WARN}.
     *
     * @return the log level
     */
    public Level getLogLevel() {
        String logLevelStr = getEnvMap().getOrDefault(descriptor.getLogLevelEnvVar(), DEFAULT_LOG_LEVEL.toString());
        try {
            return Level.valueOf(logLevelStr);
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid log level '{}' in environment variable, defaulting to {}", logLevelStr, DEFAULT_LOG_LEVEL);
            return DEFAULT_LOG_LEVEL;
        }
    }

    /**
     * Configures a dedicated Docker network for this container that will be used by Floci itself and by all
     * services that spin up additional containers.
     *
     * @return this container instance
     */
    public SELF withDedicatedNetwork() {
        if (dedicatedNetworkName != null) {
            validateDedicatedNetwork();
            return self();
        }
        String canonical = EnvironmentAliases.canonical(descriptor.getNetworkEnvVar());
        String legacy = EnvironmentAliases.legacy(canonical);
        if (getEnvMap().containsKey(canonical) || (legacy != null && getEnvMap().containsKey(legacy))) {
            throw new IllegalStateException("Explicit Docker network settings cannot be combined with a dedicated network");
        }
        String networkName = "floci-network-" + uniqueShortId();
        Network network = Network.builder()
                .createNetworkCmdModifier(cmd -> cmd.withName(networkName))
                .build();
        withNetwork(network);
        applyGeneratedEnvironment(descriptor.getNetworkEnvVar(), networkName);
        dedicatedNetworkName = networkName;
        dedicatedNetwork = network;
        return self();
    }

    private void validateDedicatedNetwork() {
        if (dedicatedNetworkName == null) {
            return;
        }
        String canonical = EnvironmentAliases.canonical(descriptor.getNetworkEnvVar());
        String legacy = EnvironmentAliases.legacy(canonical);
        if (getNetwork() != dedicatedNetwork || !dedicatedNetworkName.equals(getEnvMap().get(canonical))
                || (legacy != null && !dedicatedNetworkName.equals(getEnvMap().get(legacy)))) {
            throw new IllegalStateException("Docker network configuration no longer matches the selected dedicated network");
        }
    }

    /**
     * Returns the name of the dedicated Docker network configured for this container, or {@code null} if no
     * dedicated network is configured.
     *
     * @return the name of the dedicated Docker network, or {@code null} if not configured
     */
    public String getDedicatedNetworkName() {
        return dedicatedNetworkName;
    }

    /**
     * Disables all services in this Floci container. This is useful for testing scenarios where you want to start
     * the container without any services running and without any extra ports being exposed (e.g. to improve
     * startup performance), and then enable only the services you need.
     *
     * @return this container instance
     */
    public SELF disableAllServices() {
        serviceConfigs.forEach(ServiceConfigRef::disable);
        applyAllConfigs();
        return self();
    }

    /**
     * Returns the current configurations of all registered services, in registration order.
     *
     * @return an unmodifiable snapshot of the current service configurations
     */
    public List<AbstractServiceConfig<?>> getServiceConfigs() {
        return serviceConfigs.stream()
                .<AbstractServiceConfig<?>>map(ServiceConfigRef::get)
                .toList();
    }

    /**
     * Overrides whether the host Docker socket is mounted into the container, bypassing auto-detection.
     *
     * <p>By default (this method never called), the socket is mounted only if at least one currently
     * enabled service actually needs it (see {@link AbstractServiceConfig#requiresDockerSocket()}).
     * Calling this method overrides that auto-detection entirely, regardless of which services are enabled:
     *
     * <ul>
     *     <li>{@code withDockerSocket(false)} — never mount the socket. Useful on hosts where mounting
     *     it is broken or undesired and no Docker-backed service is actually required.</li>
     *     <li>{@code withDockerSocket(true)} — always mount the socket, even if no currently enabled
     *     service is detected as needing it.</li>
     * </ul>
     *
     * @param enabled {@code true} to always mount the Docker socket, {@code false} to never mount it
     * @return this container instance
     */
    public SELF withDockerSocket(boolean enabled) {
        this.dockerSocketOverride = enabled;
        return self();
    }

    private void configureExposedPorts() {
        withExposedPorts(descriptor.getPort());

        serviceConfigs.forEach(ref -> ref.get().applyExposedPortsToContainer(this));
    }

    private void configureEnvVars() {
        applyGlobalEnvVars();

        serviceConfigs.forEach(ref -> ref.get().applyEnvVarsToContainer(this));
    }

    private void configureFileMounts() {
        serviceConfigs.forEach(ref -> ref.get().applyFileMountsToContainer(this));
    }

    private boolean shouldBindDockerSocket() {
        return dockerSocketOverride != null ? dockerSocketOverride : isDockerSocketRequiredByServices();
    }

    private boolean isDockerSocketRequiredByServices() {
        return serviceConfigs.stream().anyMatch(ref -> ref.get().requiresDockerSocket());
    }

    private Optional<Bind> findDockerSocketBinding() {
        return getBinds().stream().filter(b -> DOCKER_SOCKET_PATH.equals(b.getVolume().getPath())).findFirst();
    }

    /**
     * Disables SELinux label separation ({@code --security-opt label=disable}) for the container while the Docker
     * socket is mounted. A confined container may not connect to the runtime socket on an SELinux host, even as
     * root, so every sibling container Floci starts would fail with {@code Permission denied}; this is what the Floci
     * documentation recommends for SELinux hosts. A container holding the runtime socket already controls the host
     * runtime, so the separation adds little for it. On hosts without SELinux the option has no effect. A
     * {@code label} option set by the caller (e.g. via {@link #withCreateContainerCmdModifier(Consumer)}) is left
     * untouched.
     *
     * @param cmd the create command, whose binds are already applied
     */
    static void disableSelinuxLabelsIfDockerSocketIsMounted(CreateContainerCmd cmd) {
        HostConfig hostConfig = cmd.getHostConfig();
        if (hostConfig == null || hostConfig.getBinds() == null
                || Arrays.stream(hostConfig.getBinds()).noneMatch(b -> DOCKER_SOCKET_PATH.equals(b.getVolume().getPath()))) {
            return;
        }

        List<String> securityOpts = hostConfig.getSecurityOpts() == null
                ? new ArrayList<>()
                : new ArrayList<>(hostConfig.getSecurityOpts());
        if (securityOpts.stream().noneMatch(opt -> opt.startsWith("label=") || opt.startsWith("label:"))) {
            securityOpts.add(SECURITY_OPT_LABEL_DISABLE);
            hostConfig.withSecurityOpts(securityOpts);
        }
    }

    private static String uniqueShortId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    /**
     * A mutable reference to the current, immutable configuration of one service. Created via
     * {@link #registerServiceConfig(AbstractServiceConfig)} and updated via
     * {@link #updateServiceConfig(ServiceConfigRef, Consumer)}.
     *
     * @param <C> the service configuration type
     */
    protected static final class ServiceConfigRef<C extends AbstractServiceConfig<?>> {

        private C config;

        private ServiceConfigRef(C config) {
            this.config = config;
        }

        /**
         * Returns the current configuration.
         *
         * @return the current configuration
         */
        public C get() {
            return config;
        }

        private void set(C config) {
            this.config = config;
        }

        @SuppressWarnings("unchecked")
        private void disable() {
            config = (C) config.toBuilder().enabled(false).build();
        }
    }
}
