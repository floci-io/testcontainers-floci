package io.floci.testcontainers.oci.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for OCI Streaming of Floci OCI.
 *
 * <p>Each stream pool runs a Redpanda broker that Floci OCI starts as a sibling container and publishes on the Docker
 * host, one host port per pool: the broker is the log of the pool's streams and serves Kafka clients. A stream stays
 * {@code CREATING} until its pool's broker has its topic. In {@code mock} mode no container is started: streams keep
 * their messages in Floci OCI's own storage and pools have no Kafka endpoint.
 *
 * <p>The control plane and the data plane are both served on the Floci OCI endpoint. The {@code messagesEndpoint}
 * returned for a stream is Floci OCI's own base URL ({@code http://localhost:4599}), so point data plane clients at
 * {@code FlociOciContainer#getEndpoint()} instead.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * StreamingConfig config = StreamingConfig.builder()
 *     .mock(true)
 *     .kafkaImage("redpandadata/redpanda:v24.2.8")
 *     .kafkaPortRange(29092, 5)
 *     .readyTimeoutSeconds(30)
 *     .build();
 * }</pre>
 */
public class StreamingConfig extends AbstractServiceConfig<StreamingConfig.Builder> {

    private static final boolean DEFAULT_MOCK = false;
    private static final String DEFAULT_KAFKA_IMAGE = "redpandadata/redpanda:v24.2.7";
    private static final int DEFAULT_KAFKA_BASE_PORT = 19092;
    private static final int DEFAULT_KAFKA_PORTS_COUNT = 10;
    private static final int DEFAULT_READY_TIMEOUT_SECONDS = 60;

    private final boolean mock;
    private final String kafkaImage;
    private final int kafkaBasePort;
    private final int kafkaPortsCount;
    private final int readyTimeoutSeconds;

    private StreamingConfig(Builder builder) {
        super(builder);
        this.mock = builder.mock;
        this.kafkaImage = builder.kafkaImage;
        this.kafkaBasePort = builder.kafkaBasePort;
        this.kafkaPortsCount = builder.kafkaPortsCount;
        this.readyTimeoutSeconds = builder.readyTimeoutSeconds;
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
     * Returns whether no Docker container is started: streams keep their messages in Floci OCI's own storage and stream
     * pools have no Kafka endpoint.
     *
     * @return {@code true} if the service is mocked
     */
    public boolean isMock() {
        return mock;
    }

    /**
     * Returns the Redpanda image each stream pool's broker runs.
     *
     * @return the Docker image
     */
    public String getKafkaImage() {
        return kafkaImage;
    }

    /**
     * Returns the first port of the host port range the stream pools' Kafka endpoints are published on.
     *
     * @return the base port
     */
    public int getKafkaBasePort() {
        return kafkaBasePort;
    }

    /**
     * Returns the number of ports of the host port range the stream pools' Kafka endpoints are published on, starting
     * from {@link #getKafkaBasePort()}.
     *
     * @return the number of ports
     */
    public int getKafkaPortsCount() {
        return kafkaPortsCount;
    }

    /**
     * Returns the last port of the host port range the stream pools' Kafka endpoints are published on.
     *
     * @return the maximum port
     */
    public int getKafkaMaxPort() {
        return kafkaBasePort + kafkaPortsCount - 1;
    }

    /**
     * Returns how long a stream pool's broker may take to start before it is marked {@code FAILED}.
     *
     * @return the timeout in seconds
     */
    public int getReadyTimeoutSeconds() {
        return readyTimeoutSeconds;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_OCI_SERVICES_STREAMING_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_OCI_SERVICES_STREAMING_MOCK", String.valueOf(mock));
            container.withEnv("FLOCI_OCI_SERVICES_STREAMING_KAFKA_IMAGE", kafkaImage);
            container.withEnv("FLOCI_OCI_SERVICES_STREAMING_KAFKA_BASE_PORT", String.valueOf(kafkaBasePort));
            container.withEnv("FLOCI_OCI_SERVICES_STREAMING_KAFKA_MAX_PORT", String.valueOf(getKafkaMaxPort()));
            container.withEnv("FLOCI_OCI_SERVICES_STREAMING_READY_TIMEOUT_SECONDS",
                    String.valueOf(readyTimeoutSeconds));
        }
    }

    @Override
    public boolean requiresDockerSocket() {
        return isEnabled() && !mock;
    }

    /**
     * Builder for {@link StreamingConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, StreamingConfig> {

        private boolean mock = DEFAULT_MOCK;
        private String kafkaImage = DEFAULT_KAFKA_IMAGE;
        private int kafkaBasePort = DEFAULT_KAFKA_BASE_PORT;
        private int kafkaPortsCount = DEFAULT_KAFKA_PORTS_COUNT;
        private int readyTimeoutSeconds = DEFAULT_READY_TIMEOUT_SECONDS;

        private Builder() {
            // Allow instantiation only via StreamingConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link StreamingConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(StreamingConfig instance) {
            super(instance);
            this.mock = instance.mock;
            this.kafkaImage = instance.kafkaImage;
            this.kafkaBasePort = instance.kafkaBasePort;
            this.kafkaPortsCount = instance.kafkaPortsCount;
            this.readyTimeoutSeconds = instance.readyTimeoutSeconds;
        }

        /**
         * Sets whether no Docker container is started: streams keep their messages in Floci OCI's own storage and
         * stream pools have no Kafka endpoint. Useful for tests without Docker.
         *
         * @param mock {@code true} to mock the service without Docker (default {@value DEFAULT_MOCK})
         * @return this builder
         */
        public Builder mock(boolean mock) {
            this.mock = mock;
            return this;
        }

        /**
         * Sets the Redpanda image each stream pool's broker runs.
         *
         * @param kafkaImage the Docker image (default {@value DEFAULT_KAFKA_IMAGE})
         * @return this builder
         */
        public Builder kafkaImage(String kafkaImage) {
            this.kafkaImage = kafkaImage;
            return this;
        }

        /**
         * Sets the host port range the stream pools' Kafka endpoints are published on, one port per stream pool. Floci
         * itself allows 19092-19191; this module defaults to 10 ports, i.e. 10 concurrent stream pools.
         *
         * @param basePort the first port of the range (default {@value DEFAULT_KAFKA_BASE_PORT})
         * @param amount   the number of ports in the range (default {@value DEFAULT_KAFKA_PORTS_COUNT})
         * @return this builder
         */
        public Builder kafkaPortRange(int basePort, int amount) {
            this.kafkaBasePort = basePort;
            this.kafkaPortsCount = amount;
            return this;
        }

        /**
         * Sets how long a stream pool's broker may take to start before it is marked {@code FAILED}. Not applicable in
         * {@code mock} mode.
         *
         * @param readyTimeoutSeconds the timeout in seconds (default {@value DEFAULT_READY_TIMEOUT_SECONDS})
         * @return this builder
         */
        public Builder readyTimeoutSeconds(int readyTimeoutSeconds) {
            this.readyTimeoutSeconds = readyTimeoutSeconds;
            return this;
        }

        /**
         * Creates an immutable {@link StreamingConfig} from this builder.
         *
         * @return the OCI Streaming configuration
         */
        @Override
        public StreamingConfig build() {
            return new StreamingConfig(this);
        }
    }
}
