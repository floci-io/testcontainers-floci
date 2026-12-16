package io.floci.testcontainers.config.services;

import org.testcontainers.containers.Container;

import java.util.Optional;

/**
 * Configuration for Glue-specific container settings.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * GlueConfig config = GlueConfig.builder()
 *     .build();
 * }</pre>
 */
public class GlueConfig extends AbstractServiceConfig<GlueConfig.Builder> {

    private static final int DEFAULT_JOB_RUN_DURATION_SECONDS = 0;
    private static final int DEFAULT_CRAWLER_RUN_DURATION_SECONDS = 0;
    private static final String DEFAULT_RUNNER_MODE = "immediate";
    private static final String DOCKER_RUNNER_MODE = "docker";
    private static final String DEFAULT_IMAGE = "public.ecr.aws/glue/aws-glue-libs:5";

    private final int jobRunDurationSeconds;
    private final int crawlerRunDurationSeconds;
    private final String runnerMode;
    private final String image;
    private final String dockerNetwork;

    private GlueConfig(Builder builder) {
        super(builder);
        this.jobRunDurationSeconds = builder.jobRunDurationSeconds;
        this.crawlerRunDurationSeconds = builder.crawlerRunDurationSeconds;
        this.runnerMode = builder.runnerMode;
        this.image = builder.image;
        this.dockerNetwork = builder.dockerNetwork;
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
     * Returns how long, in seconds, a job run stays {@code RUNNING} before it succeeds.
     *
     * <p>{@code 0} means a run succeeds as soon as it starts.
     *
     * @return how long, in seconds, a job run stays {@code RUNNING} before it succeeds
     */
    public int getJobRunDurationSeconds() {
        return jobRunDurationSeconds;
    }

    /**
     * Returns how long, in seconds, a crawl keeps the crawler {@code RUNNING} before it succeeds.
     *
     * <p>{@code 0} means a crawl finishes as soon as it starts.
     *
     * @return how long, in seconds, a crawl keeps the crawler {@code RUNNING} before it succeeds
     */
    public int getCrawlerRunDurationSeconds() {
        return crawlerRunDurationSeconds;
    }

    /**
     * Returns how a Spark ({@code glueetl}) job run executes: {@code immediate} or {@code docker}.
     *
     * @return the runner mode
     */
    public String getRunnerMode() {
        return runnerMode;
    }

    /**
     * Returns the image a {@code docker} job run uses.
     *
     * @return the image of {@code docker} job runs
     */
    public String getImage() {
        return image;
    }

    /**
     * Returns the Docker network a {@code docker} job run's container joins.
     *
     * @return the Docker network, or {@link Optional#empty()} if not configured
     */
    public Optional<String> getDockerNetwork() {
        return Optional.ofNullable(dockerNetwork);
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_SERVICES_GLUE_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_SERVICES_GLUE_JOB_RUN_DURATION_SECONDS", String.valueOf(jobRunDurationSeconds));
            container.withEnv("FLOCI_SERVICES_GLUE_CRAWLER_RUN_DURATION_SECONDS", String.valueOf(crawlerRunDurationSeconds));
            container.withEnv("FLOCI_SERVICES_GLUE_RUNNER_MODE", runnerMode);
            container.withEnv("FLOCI_SERVICES_GLUE_IMAGE", image);
            if (dockerNetwork != null) {
                container.withEnv("FLOCI_SERVICES_GLUE_DOCKER_NETWORK", dockerNetwork);
            }
        }
    }

    /**
     * Returns {@code true} while enabled with the {@code docker} runner mode, the only mode that runs job scripts in
     * containers.
     */
    @Override
    public boolean requiresDockerSocket() {
        return isEnabled() && DOCKER_RUNNER_MODE.equalsIgnoreCase(runnerMode);
    }

    /**
     * Builder for {@link GlueConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, GlueConfig> {

        private int jobRunDurationSeconds = DEFAULT_JOB_RUN_DURATION_SECONDS;
        private int crawlerRunDurationSeconds = DEFAULT_CRAWLER_RUN_DURATION_SECONDS;
        private String runnerMode = DEFAULT_RUNNER_MODE;
        private String image = DEFAULT_IMAGE;
        private String dockerNetwork;

        private Builder() {
            // Allow instantiation only via GlueConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link GlueConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(GlueConfig instance) {
            super(instance);
            this.jobRunDurationSeconds = instance.getJobRunDurationSeconds();
            this.crawlerRunDurationSeconds = instance.getCrawlerRunDurationSeconds();
            this.runnerMode = instance.getRunnerMode();
            this.image = instance.getImage();
            this.dockerNetwork = instance.getDockerNetwork().orElse(null);
        }

        /**
         * Sets how long, in seconds, a job run stays {@code RUNNING} before it succeeds.
         *
         * <p>{@code 0} means a run succeeds as soon as it starts.
         *
         * @param jobRunDurationSeconds how long, in seconds, a job run stays {@code RUNNING} before it succeeds (default {@value DEFAULT_JOB_RUN_DURATION_SECONDS})
         * @return this builder
         */
        public Builder jobRunDurationSeconds(int jobRunDurationSeconds) {
            this.jobRunDurationSeconds = jobRunDurationSeconds;
            return this;
        }

        /**
         * Sets how long, in seconds, a crawl keeps the crawler {@code RUNNING} before it succeeds.
         *
         * <p>{@code 0} means a crawl finishes as soon as it starts.
         *
         * @param crawlerRunDurationSeconds how long, in seconds, a crawl keeps the crawler {@code RUNNING} before it succeeds (default {@value DEFAULT_CRAWLER_RUN_DURATION_SECONDS})
         * @return this builder
         */
        public Builder crawlerRunDurationSeconds(int crawlerRunDurationSeconds) {
            this.crawlerRunDurationSeconds = crawlerRunDurationSeconds;
            return this;
        }

        /**
         * Sets how a Spark ({@code glueetl}) job run executes: {@code immediate} follows Glue's state machine and
         * runs no script; {@code docker} runs the job's script in a container of {@link #image(String)}, which needs
         * the Docker socket and about 7 GB of disk for the image.
         *
         * @param runnerMode {@code immediate} or {@code docker} (default {@value DEFAULT_RUNNER_MODE})
         * @return this builder
         */
        public Builder runnerMode(String runnerMode) {
            this.runnerMode = runnerMode;
            return this;
        }

        /**
         * Sets the image a {@code docker} job run uses; the default is AWS's image for running Glue 5.0 jobs locally.
         *
         * @param image the image of {@code docker} job runs (default {@value DEFAULT_IMAGE})
         * @return this builder
         */
        public Builder image(String image) {
            this.image = image;
            return this;
        }

        /**
         * Sets the Docker network a {@code docker} job run's container joins; Floci's global default when unset.
         *
         * @param dockerNetwork the Docker network, or {@code null} to use Floci's default
         * @return this builder
         */
        public Builder dockerNetwork(String dockerNetwork) {
            this.dockerNetwork = dockerNetwork;
            return this;
        }

        /**
         * Creates an immutable {@link GlueConfig} from this builder.
         *
         * @return the Glue configuration
         */
        @Override
        public GlueConfig build() {
            return new GlueConfig(this);
        }
    }
}
