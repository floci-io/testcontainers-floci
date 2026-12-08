package io.floci.testcontainers.config.services;

import org.testcontainers.containers.Container;

import java.util.Optional;

/**
 * Configuration for EMR on EKS (EMR Containers)-specific container settings.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * EmrContainersConfig config = EmrContainersConfig.builder()
 *     .runnerMode("docker")
 *     .build();
 * }</pre>
 */
public class EmrContainersConfig extends AbstractServiceConfig<EmrContainersConfig.Builder> {

    private static final int DEFAULT_JOB_RUN_DURATION_SECONDS = 0;
    private static final String DEFAULT_RUNNER_MODE = "immediate";
    private static final String DOCKER_RUNNER_MODE = "docker";
    private static final boolean DEFAULT_RECONCILE_CONTAINERS_ON_STARTUP = true;

    private final int jobRunDurationSeconds;
    private final String runnerMode;
    private final String dockerNetwork;
    private final String imageTemplate;
    private final String gatewayImageTemplate;
    private final boolean reconcileContainersOnStartup;

    private EmrContainersConfig(Builder builder) {
        super(builder);
        this.jobRunDurationSeconds = builder.jobRunDurationSeconds;
        this.runnerMode = builder.runnerMode;
        this.dockerNetwork = builder.dockerNetwork;
        this.imageTemplate = builder.imageTemplate;
        this.gatewayImageTemplate = builder.gatewayImageTemplate;
        this.reconcileContainersOnStartup = builder.reconcileContainersOnStartup;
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
     * Returns how long, in seconds, a job run stays {@code RUNNING} before it completes in the {@code immediate}
     * runner mode.
     *
     * <p>{@code 0} completes a job run as soon as it is submitted.
     *
     * @return how long, in seconds, a job run stays {@code RUNNING} in the {@code immediate} runner mode
     */
    public int getJobRunDurationSeconds() {
        return jobRunDurationSeconds;
    }

    /**
     * Returns the runner mode of EMR on EKS (EMR Containers) job runs.
     *
     * <p>{@code immediate} follows the job run states without running anything; {@code docker} runs each job run's Spark job, its
     * {@code spark-submit} or {@code spark-sql}, in a container of its release's EMR on EKS image, which needs the Docker
     * socket.
     *
     * @return the runner mode of EMR on EKS (EMR Containers) job runs
     */
    public String getRunnerMode() {
        return runnerMode;
    }

    /**
     * Returns the Docker network the containers of the {@code docker} runner mode join.
     *
     * @return the Docker network the containers of the {@code docker} runner mode join, or empty to keep Floci's default
     */
    public Optional<String> getDockerNetwork() {
        return Optional.ofNullable(dockerNetwork);
    }

    /**
     * Returns the image a {@code docker} job run uses when it names no custom image, with {@code %s} standing for
     * its release's container image tag.
     *
     * <p>For example {@code registry.internal/emr-on-eks/spark/%s}, where {@code %s} becomes
     * {@code emr-7.2.0:20240610} for the release {@code emr-7.2.0-20240610}. If unset, Floci uses the release's base
     * image on Amazon ECR Public.
     *
     * @return the job run image template, or empty to keep Floci's default
     */
    public Optional<String> getImageTemplate() {
        return Optional.ofNullable(imageTemplate);
    }

    /**
     * Returns the image a managed endpoint's Jupyter Enterprise Gateway and its kernels run in, in the
     * {@code docker} runner mode, {@code %s} standing for the release's container image tag.
     *
     * @return the gateway image template, or {@link Optional#empty()} if not configured
     */
    public Optional<String> getGatewayImageTemplate() {
        return Optional.ofNullable(gatewayImageTemplate);
    }

    /**
     * Returns whether Floci removes, in the {@code docker} runner mode, every EMR on EKS driver a previous run of
     * the same Floci left on the Docker daemon before its first job run starts.
     *
     * <p>Turn it off when two Floci instances share a daemon with the same port and no resource namespace.
     *
     * @return {@code true} if leftover EMR on EKS drivers are removed on startup
     */
    public boolean isReconcileContainersOnStartup() {
        return reconcileContainersOnStartup;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_SERVICES_EMRCONTAINERS_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_SERVICES_EMRCONTAINERS_JOB_RUN_DURATION_SECONDS", String.valueOf(jobRunDurationSeconds));
            container.withEnv("FLOCI_SERVICES_EMRCONTAINERS_RUNNER_MODE", runnerMode);

            if (dockerNetwork != null) {
                container.withEnv("FLOCI_SERVICES_EMRCONTAINERS_DOCKER_NETWORK", dockerNetwork);
            }

            if (imageTemplate != null) {
                container.withEnv("FLOCI_SERVICES_EMRCONTAINERS_IMAGE_TEMPLATE", imageTemplate);
            }

            if (gatewayImageTemplate != null) {
                container.withEnv("FLOCI_SERVICES_EMRCONTAINERS_GATEWAY_IMAGE_TEMPLATE", gatewayImageTemplate);
            }

            container.withEnv("FLOCI_SERVICES_EMRCONTAINERS_RECONCILE_CONTAINERS_ON_STARTUP", String.valueOf(reconcileContainersOnStartup));
        }
    }

    /**
     * Returns {@code true} while enabled with the {@code docker} runner mode, the only mode that runs job runs and
     * managed endpoints in containers.
     */
    @Override
    public boolean requiresDockerSocket() {
        return isEnabled() && DOCKER_RUNNER_MODE.equalsIgnoreCase(runnerMode);
    }

    /**
     * Builder for {@link EmrContainersConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, EmrContainersConfig> {

        private int jobRunDurationSeconds = DEFAULT_JOB_RUN_DURATION_SECONDS;
        private String runnerMode = DEFAULT_RUNNER_MODE;
        private String dockerNetwork;
        private String imageTemplate;
        private String gatewayImageTemplate;
        private boolean reconcileContainersOnStartup = DEFAULT_RECONCILE_CONTAINERS_ON_STARTUP;

        private Builder() {
            // Allow instantiation only via EmrContainersConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link EmrContainersConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(EmrContainersConfig instance) {
            super(instance);
            this.jobRunDurationSeconds = instance.getJobRunDurationSeconds();
            this.runnerMode = instance.getRunnerMode();
            this.dockerNetwork = instance.getDockerNetwork().orElse(null);
            this.imageTemplate = instance.getImageTemplate().orElse(null);
            this.gatewayImageTemplate = instance.getGatewayImageTemplate().orElse(null);
            this.reconcileContainersOnStartup = instance.isReconcileContainersOnStartup();
        }

        /**
         * Sets how long, in seconds, a job run stays {@code RUNNING} before it completes in the {@code immediate}
         * runner mode.
         *
         * <p>{@code 0} completes a job run as soon as it is submitted.
         *
         * @param jobRunDurationSeconds how long, in seconds, a job run stays {@code RUNNING} in the {@code immediate} runner mode (default {@value DEFAULT_JOB_RUN_DURATION_SECONDS})
         * @return this builder
         */
        public Builder jobRunDurationSeconds(int jobRunDurationSeconds) {
            this.jobRunDurationSeconds = jobRunDurationSeconds;
            return this;
        }

        /**
         * Sets the runner mode of EMR on EKS (EMR Containers) job runs.
         *
         * <p>{@code immediate} follows the job run states without running anything; {@code docker} runs each job run's Spark job, its
     * {@code spark-submit} or {@code spark-sql}, in a container of its release's EMR on EKS image, which needs the Docker
     * socket.
         *
         * @param runnerMode the runner mode of EMR on EKS (EMR Containers) job runs (default {@value DEFAULT_RUNNER_MODE})
         * @return this builder
         */
        public Builder runnerMode(String runnerMode) {
            this.runnerMode = runnerMode;
            return this;
        }

        /**
         * Sets the Docker network the containers of the {@code docker} runner mode join.
         *
         * @param dockerNetwork the Docker network the containers of the {@code docker} runner mode join, or {@code null} to keep Floci's default
         * @return this builder
         */
        public Builder dockerNetwork(String dockerNetwork) {
            this.dockerNetwork = dockerNetwork;
            return this;
        }

        /**
         * Sets the image a {@code docker} job run uses when it names no custom image, with {@code %s} standing for
         * its release's container image tag.
         *
         * <p>For example {@code registry.internal/emr-on-eks/spark/%s}, where {@code %s} becomes
         * {@code emr-7.2.0:20240610} for the release {@code emr-7.2.0-20240610}. If unset, Floci uses the release's
         * base image on Amazon ECR Public.
         *
         * @param imageTemplate the job run image template, or {@code null} to keep Floci's default
         * @return this builder
         */
        public Builder imageTemplate(String imageTemplate) {
            this.imageTemplate = imageTemplate;
            return this;
        }

        /**
         * Sets the image a managed endpoint's Jupyter Enterprise Gateway and its kernels run in, in the {@code docker}
         * runner mode, with {@code %s} standing for the release's container image tag, for example
         * {@code registry.internal/emr-on-eks/notebook-spark/%s}. If unset, Floci uses the release's
         * {@code notebook-spark} image on Amazon ECR Public.
         *
         * @param gatewayImageTemplate the gateway image template, or {@code null} to use Floci's default
         * @return this builder
         */
        public Builder gatewayImageTemplate(String gatewayImageTemplate) {
            this.gatewayImageTemplate = gatewayImageTemplate;
            return this;
        }

        /**
         * Sets whether Floci removes, in the {@code docker} runner mode, every EMR on EKS driver a previous run of
         * the same Floci left on the Docker daemon before its first job run starts.
         *
         * <p>Turn it off when two Floci instances share a daemon with the same port and no resource namespace.
         *
         * @param reconcileContainersOnStartup {@code true} to remove leftover EMR on EKS drivers on startup (default {@value DEFAULT_RECONCILE_CONTAINERS_ON_STARTUP})
         * @return this builder
         */
        public Builder reconcileContainersOnStartup(boolean reconcileContainersOnStartup) {
            this.reconcileContainersOnStartup = reconcileContainersOnStartup;
            return this;
        }

        /**
         * Creates an immutable {@link EmrContainersConfig} from this builder.
         *
         * @return the EMR on EKS (EMR Containers) configuration
         */
        @Override
        public EmrContainersConfig build() {
            return new EmrContainersConfig(this);
        }
    }
}
