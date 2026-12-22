package io.floci.testcontainers.oci.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.core.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class StreamingConfigTest {

    @Test
    void shouldApplyDefaultStreamingConfig() {
        StreamingConfig config = StreamingConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.isMock()).isFalse();
        assertThat(config.getKafkaImage()).isEqualTo("redpandadata/redpanda:v24.2.7");
        assertThat(config.getKafkaBasePort()).isEqualTo(19092);
        assertThat(config.getKafkaPortsCount()).isEqualTo(10);
        assertThat(config.getKafkaMaxPort()).isEqualTo(19101);
        assertThat(config.getReadyTimeoutSeconds()).isEqualTo(60);
    }

    @Test
    void shouldApplyCustomStreamingConfig() {
        StreamingConfig config = StreamingConfig.builder()
                .enabled(false)
                .mock(true)
                .kafkaImage("redpandadata/redpanda:v24.2.8")
                .kafkaPortRange(29092, 5)
                .readyTimeoutSeconds(30)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.isMock()).isTrue();
        assertThat(config.getKafkaImage()).isEqualTo("redpandadata/redpanda:v24.2.8");
        assertThat(config.getKafkaBasePort()).isEqualTo(29092);
        assertThat(config.getKafkaPortsCount()).isEqualTo(5);
        assertThat(config.getKafkaMaxPort()).isEqualTo(29096);
        assertThat(config.getReadyTimeoutSeconds()).isEqualTo(30);
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        StreamingConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_STREAMING_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_STREAMING_MOCK", "false")
                .containsEntry("FLOCI_OCI_SERVICES_STREAMING_KAFKA_IMAGE", "redpandadata/redpanda:v24.2.7")
                .containsEntry("FLOCI_OCI_SERVICES_STREAMING_KAFKA_BASE_PORT", "19092")
                .containsEntry("FLOCI_OCI_SERVICES_STREAMING_KAFKA_MAX_PORT", "19101")
                .containsEntry("FLOCI_OCI_SERVICES_STREAMING_READY_TIMEOUT_SECONDS", "60");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        StreamingConfig.builder()
                .mock(true)
                .kafkaImage("redpandadata/redpanda:v24.2.8")
                .kafkaPortRange(29092, 5)
                .readyTimeoutSeconds(30)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_STREAMING_ENABLED", "true")
                .containsEntry("FLOCI_OCI_SERVICES_STREAMING_MOCK", "true")
                .containsEntry("FLOCI_OCI_SERVICES_STREAMING_KAFKA_IMAGE", "redpandadata/redpanda:v24.2.8")
                .containsEntry("FLOCI_OCI_SERVICES_STREAMING_KAFKA_BASE_PORT", "29092")
                .containsEntry("FLOCI_OCI_SERVICES_STREAMING_KAFKA_MAX_PORT", "29096")
                .containsEntry("FLOCI_OCI_SERVICES_STREAMING_READY_TIMEOUT_SECONDS", "30");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        StreamingConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_OCI_SERVICES_STREAMING_ENABLED", "false")
                .doesNotContainKey("FLOCI_OCI_SERVICES_STREAMING_MOCK")
                .doesNotContainKey("FLOCI_OCI_SERVICES_STREAMING_KAFKA_IMAGE")
                .doesNotContainKey("FLOCI_OCI_SERVICES_STREAMING_KAFKA_BASE_PORT")
                .doesNotContainKey("FLOCI_OCI_SERVICES_STREAMING_KAFKA_MAX_PORT")
                .doesNotContainKey("FLOCI_OCI_SERVICES_STREAMING_READY_TIMEOUT_SECONDS");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        StreamingConfig config = StreamingConfig.builder()
                .enabled(false)
                .mock(true)
                .kafkaImage("redpandadata/redpanda:v24.2.8")
                .kafkaPortRange(29092, 5)
                .readyTimeoutSeconds(30)
                .build();
        StreamingConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.isMock()).isTrue();
        assertThat(copy.getKafkaImage()).isEqualTo("redpandadata/redpanda:v24.2.8");
        assertThat(copy.getKafkaBasePort()).isEqualTo(29092);
        assertThat(copy.getKafkaPortsCount()).isEqualTo(5);
        assertThat(copy.getKafkaMaxPort()).isEqualTo(29096);
        assertThat(copy.getReadyTimeoutSeconds()).isEqualTo(30);
    }

    @Test
    void shouldRequireDockerSocketWhileEnabledAndNotMocked() {
        assertThat(StreamingConfig.builder().mock(false).build().requiresDockerSocket()).isTrue();
        assertThat(StreamingConfig.builder().mock(true).build().requiresDockerSocket()).isFalse();
        assertThat(StreamingConfig.builder().enabled(false).mock(false).build().requiresDockerSocket()).isFalse();
    }
}
