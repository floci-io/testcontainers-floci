package io.floci.testcontainers.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class DynamoDbConfigTest {

    @Test
    void shouldApplyDefaultDynamoDbConfig() {
        DynamoDbConfig config = DynamoDbConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.getVectorIndexAllocationSeconds()).isEqualTo(4);
        assertThat(config.getVectorIndexBackfillSeconds()).isEqualTo(10);
        assertThat(config.getBackend()).isEqualTo("native");
        assertThat(config.getLocalEndpoint()).isEmpty();
        assertThat(config.getLocalConnectTimeoutSeconds()).isEqualTo(2);
        assertThat(config.getLocalRequestTimeoutSeconds()).isEqualTo(10);
        assertThat(config.getLatestRestorableLagSeconds()).isEqualTo(300);
        assertThat(config.getStreamShardCount()).isEqualTo(1);
        assertThat(config.getStreamShardRolloverSeconds()).isEqualTo(0L);
        assertThat(config.isStreamIteratorExpiryEnabled()).isFalse();
        assertThat(config.isStreamRetentionEnabled()).isFalse();
        assertThat(config.getStreamMaxRecords()).isEqualTo(1000);
        assertThat(config.isTransactionConflictsEnabled()).isFalse();
        assertThat(config.isRandomizeAttributeOrder()).isTrue();
    }

    @Test
    void shouldApplyCustomDynamoDbConfig() {
        DynamoDbConfig config = DynamoDbConfig.builder()
                .enabled(false)
                .vectorIndexAllocationSeconds(1)
                .vectorIndexBackfillSeconds(2)
                .backend("local")
                .localEndpoint("http://dynamodb-local:8000")
                .localConnectTimeoutSeconds(5)
                .localRequestTimeoutSeconds(30)
                .latestRestorableLagSeconds(10)
                .streamShardCount(4)
                .streamShardRolloverSeconds(3600L)
                .streamIteratorExpiryEnabled(true)
                .streamRetentionEnabled(true)
                .streamMaxRecords(5000)
                .transactionConflictsEnabled(true)
                .randomizeAttributeOrder(false)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.getVectorIndexAllocationSeconds()).isEqualTo(1);
        assertThat(config.getVectorIndexBackfillSeconds()).isEqualTo(2);
        assertThat(config.getBackend()).isEqualTo("local");
        assertThat(config.getLocalEndpoint()).contains("http://dynamodb-local:8000");
        assertThat(config.getLocalConnectTimeoutSeconds()).isEqualTo(5);
        assertThat(config.getLocalRequestTimeoutSeconds()).isEqualTo(30);
        assertThat(config.getLatestRestorableLagSeconds()).isEqualTo(10);
        assertThat(config.getStreamShardCount()).isEqualTo(4);
        assertThat(config.getStreamShardRolloverSeconds()).isEqualTo(3600L);
        assertThat(config.isStreamIteratorExpiryEnabled()).isTrue();
        assertThat(config.isStreamRetentionEnabled()).isTrue();
        assertThat(config.getStreamMaxRecords()).isEqualTo(5000);
        assertThat(config.isTransactionConflictsEnabled()).isTrue();
        assertThat(config.isRandomizeAttributeOrder()).isFalse();
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        DynamoDbConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_DYNAMODB_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_VECTOR_INDEX_ALLOCATION_SECONDS", "4")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_VECTOR_INDEX_BACKFILL_SECONDS", "10")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_BACKEND", "native")
                .doesNotContainKey("FLOCI_SERVICES_DYNAMODB_LOCAL_ENDPOINT")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_LOCAL_CONNECT_TIMEOUT_SECONDS", "2")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_LOCAL_REQUEST_TIMEOUT_SECONDS", "10")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_LATEST_RESTORABLE_LAG_SECONDS", "300")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_STREAM_SHARD_COUNT", "1")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_STREAM_SHARD_ROLLOVER_SECONDS", "0")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_STREAM_ITERATOR_EXPIRY_ENABLED", "false")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_STREAM_RETENTION_ENABLED", "false")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_STREAM_MAX_RECORDS", "1000")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_TRANSACTION_CONFLICTS_ENABLED", "false")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_RANDOMIZE_ATTRIBUTE_ORDER", "true");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        DynamoDbConfig.builder()
                .vectorIndexAllocationSeconds(1)
                .vectorIndexBackfillSeconds(2)
                .backend("local")
                .localEndpoint("http://dynamodb-local:8000")
                .localConnectTimeoutSeconds(5)
                .localRequestTimeoutSeconds(30)
                .latestRestorableLagSeconds(10)
                .streamShardCount(4)
                .streamShardRolloverSeconds(3600L)
                .streamIteratorExpiryEnabled(true)
                .streamRetentionEnabled(true)
                .streamMaxRecords(5000)
                .transactionConflictsEnabled(true)
                .randomizeAttributeOrder(false)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_DYNAMODB_VECTOR_INDEX_ALLOCATION_SECONDS", "1")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_VECTOR_INDEX_BACKFILL_SECONDS", "2")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_BACKEND", "local")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_LOCAL_ENDPOINT", "http://dynamodb-local:8000")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_LOCAL_CONNECT_TIMEOUT_SECONDS", "5")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_LOCAL_REQUEST_TIMEOUT_SECONDS", "30")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_LATEST_RESTORABLE_LAG_SECONDS", "10")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_STREAM_SHARD_COUNT", "4")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_STREAM_SHARD_ROLLOVER_SECONDS", "3600")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_STREAM_ITERATOR_EXPIRY_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_STREAM_RETENTION_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_STREAM_MAX_RECORDS", "5000")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_TRANSACTION_CONFLICTS_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_DYNAMODB_RANDOMIZE_ATTRIBUTE_ORDER", "false");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        DynamoDbConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_DYNAMODB_ENABLED", "false")
                .doesNotContainKey("FLOCI_SERVICES_DYNAMODB_VECTOR_INDEX_ALLOCATION_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_DYNAMODB_VECTOR_INDEX_BACKFILL_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_DYNAMODB_BACKEND")
                .doesNotContainKey("FLOCI_SERVICES_DYNAMODB_LOCAL_ENDPOINT")
                .doesNotContainKey("FLOCI_SERVICES_DYNAMODB_LOCAL_CONNECT_TIMEOUT_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_DYNAMODB_LOCAL_REQUEST_TIMEOUT_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_DYNAMODB_LATEST_RESTORABLE_LAG_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_DYNAMODB_STREAM_SHARD_COUNT")
                .doesNotContainKey("FLOCI_SERVICES_DYNAMODB_STREAM_SHARD_ROLLOVER_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_DYNAMODB_STREAM_ITERATOR_EXPIRY_ENABLED")
                .doesNotContainKey("FLOCI_SERVICES_DYNAMODB_STREAM_RETENTION_ENABLED")
                .doesNotContainKey("FLOCI_SERVICES_DYNAMODB_STREAM_MAX_RECORDS")
                .doesNotContainKey("FLOCI_SERVICES_DYNAMODB_TRANSACTION_CONFLICTS_ENABLED")
                .doesNotContainKey("FLOCI_SERVICES_DYNAMODB_RANDOMIZE_ATTRIBUTE_ORDER");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        DynamoDbConfig config = DynamoDbConfig.builder()
                .enabled(false)
                .vectorIndexAllocationSeconds(1)
                .vectorIndexBackfillSeconds(2)
                .backend("local")
                .localEndpoint("http://dynamodb-local:8000")
                .localConnectTimeoutSeconds(5)
                .localRequestTimeoutSeconds(30)
                .latestRestorableLagSeconds(10)
                .streamShardCount(4)
                .streamShardRolloverSeconds(3600L)
                .streamIteratorExpiryEnabled(true)
                .streamRetentionEnabled(true)
                .streamMaxRecords(5000)
                .transactionConflictsEnabled(true)
                .randomizeAttributeOrder(false)
                .build();
        DynamoDbConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.getVectorIndexAllocationSeconds()).isEqualTo(1);
        assertThat(copy.getVectorIndexBackfillSeconds()).isEqualTo(2);
        assertThat(copy.getBackend()).isEqualTo("local");
        assertThat(copy.getLocalEndpoint()).contains("http://dynamodb-local:8000");
        assertThat(copy.getLocalConnectTimeoutSeconds()).isEqualTo(5);
        assertThat(copy.getLocalRequestTimeoutSeconds()).isEqualTo(30);
        assertThat(copy.getLatestRestorableLagSeconds()).isEqualTo(10);
        assertThat(copy.getStreamShardCount()).isEqualTo(4);
        assertThat(copy.getStreamShardRolloverSeconds()).isEqualTo(3600L);
        assertThat(copy.isStreamIteratorExpiryEnabled()).isTrue();
        assertThat(copy.isStreamRetentionEnabled()).isTrue();
        assertThat(copy.getStreamMaxRecords()).isEqualTo(5000);
        assertThat(copy.isTransactionConflictsEnabled()).isTrue();
        assertThat(copy.isRandomizeAttributeOrder()).isFalse();
    }

}
