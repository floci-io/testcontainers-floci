package io.floci.testcontainers.config.services;

import org.testcontainers.containers.Container;

import java.util.Optional;

/**
 * Configuration for DynamoDB-specific container settings.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * DynamoDbConfig config = DynamoDbConfig.builder()
 *     .build();
 * }</pre>
 */
public class DynamoDbConfig extends AbstractServiceConfig<DynamoDbConfig.Builder> {

    private static final int DEFAULT_VECTOR_INDEX_ALLOCATION_SECONDS = 4;
    private static final int DEFAULT_VECTOR_INDEX_BACKFILL_SECONDS = 10;
    private static final String DEFAULT_BACKEND = "native";
    private static final int DEFAULT_LOCAL_CONNECT_TIMEOUT_SECONDS = 2;
    private static final int DEFAULT_LOCAL_REQUEST_TIMEOUT_SECONDS = 10;
    private static final int DEFAULT_LATEST_RESTORABLE_LAG_SECONDS = 300;
    private static final int DEFAULT_STREAM_SHARD_COUNT = 1;
    private static final long DEFAULT_STREAM_SHARD_ROLLOVER_SECONDS = 0L;
    private static final boolean DEFAULT_STREAM_ITERATOR_EXPIRY_ENABLED = false;
    private static final boolean DEFAULT_STREAM_RETENTION_ENABLED = false;
    private static final int DEFAULT_STREAM_MAX_RECORDS = 1000;
    private static final boolean DEFAULT_TRANSACTION_CONFLICTS_ENABLED = false;
    private static final boolean DEFAULT_RANDOMIZE_ATTRIBUTE_ORDER = true;

    private final int vectorIndexAllocationSeconds;
    private final int vectorIndexBackfillSeconds;
    private final String backend;
    private final String localEndpoint;
    private final int localConnectTimeoutSeconds;
    private final int localRequestTimeoutSeconds;
    private final int latestRestorableLagSeconds;
    private final int streamShardCount;
    private final long streamShardRolloverSeconds;
    private final boolean streamIteratorExpiryEnabled;
    private final boolean streamRetentionEnabled;
    private final int streamMaxRecords;
    private final boolean transactionConflictsEnabled;
    private final boolean randomizeAttributeOrder;

    private DynamoDbConfig(Builder builder) {
        super(builder);
        this.vectorIndexAllocationSeconds = builder.vectorIndexAllocationSeconds;
        this.vectorIndexBackfillSeconds = builder.vectorIndexBackfillSeconds;
        this.backend = builder.backend;
        this.localEndpoint = builder.localEndpoint;
        this.localConnectTimeoutSeconds = builder.localConnectTimeoutSeconds;
        this.localRequestTimeoutSeconds = builder.localRequestTimeoutSeconds;
        this.latestRestorableLagSeconds = builder.latestRestorableLagSeconds;
        this.streamShardCount = builder.streamShardCount;
        this.streamShardRolloverSeconds = builder.streamShardRolloverSeconds;
        this.streamIteratorExpiryEnabled = builder.streamIteratorExpiryEnabled;
        this.streamRetentionEnabled = builder.streamRetentionEnabled;
        this.streamMaxRecords = builder.streamMaxRecords;
        this.transactionConflictsEnabled = builder.transactionConflictsEnabled;
        this.randomizeAttributeOrder = builder.randomizeAttributeOrder;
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
     * Returns the number of seconds a vector index added by UpdateTable spends in the resource allocation
     * phase.
     *
     * <p>During this phase the table reads {@code UPDATING}, the index reads {@code CREATING} with
     * {@code Backfilling} false, and a delete of that index is refused.
     *
     * @return the number of seconds a vector index added by UpdateTable spends in the resource allocation phase
     */
    public int getVectorIndexAllocationSeconds() {
        return vectorIndexAllocationSeconds;
    }

    /**
     * Returns the number of seconds a vector index added by UpdateTable then spends backfilling.
     *
     * <p>During this phase the table reads {@code ACTIVE} and the index reads {@code CREATING} with
     * {@code Backfilling} true. A vector index created by CreateTable skips both phases and is {@code ACTIVE}
     * at once.
     *
     * @return the number of seconds a vector index added by UpdateTable then spends backfilling
     */
    public int getVectorIndexBackfillSeconds() {
        return vectorIndexBackfillSeconds;
    }

    /**
     * Returns the engine behind the DynamoDB API: {@code native} or {@code local}.
     *
     * <p>With {@code local}, Floci forwards requests to the DynamoDB Local instance configured via the local
     * endpoint.
     *
     * @return the engine behind the DynamoDB API: {@code native} or {@code local}
     */
    public String getBackend() {
        return backend;
    }

    /**
     * Returns the DynamoDB Local base URL.
     *
     * <p>Required when the backend is {@code local}.
     *
     * @return the DynamoDB Local base URL, or {@link Optional#empty()} if not configured
     */
    public Optional<String> getLocalEndpoint() {
        return Optional.ofNullable(localEndpoint);
    }

    /**
     * Returns the connect timeout in seconds for requests to the DynamoDB Local backend.
     *
     * @return the connect timeout in seconds for requests to the DynamoDB Local backend
     */
    public int getLocalConnectTimeoutSeconds() {
        return localConnectTimeoutSeconds;
    }

    /**
     * Returns the request timeout in seconds for requests to the DynamoDB Local backend.
     *
     * @return the request timeout in seconds for requests to the DynamoDB Local backend
     */
    public int getLocalRequestTimeoutSeconds() {
        return localRequestTimeoutSeconds;
    }

    /**
     * Returns the time, in seconds, the {@code LatestRestorableDateTime} of point-in-time recovery trails the current time.
     *
     * <p>AWS keeps it about five minutes behind.
     *
     * @return the time, in seconds, the {@code LatestRestorableDateTime} of point-in-time recovery trails the current time
     */
    public int getLatestRestorableLagSeconds() {
        return latestRestorableLagSeconds;
    }

    /**
     * Returns the number of open shards in each DynamoDB stream of the native engine.
     *
     * @return the number of open shards per stream
     */
    public int getStreamShardCount() {
        return streamShardCount;
    }

    /**
     * Returns the seconds a stream shard of the native engine stays open before a child shard takes its keys.
     *
     * @return the shard rollover interval in seconds, {@code 0} to keep shards open
     */
    public long getStreamShardRolloverSeconds() {
        return streamShardRolloverSeconds;
    }

    /**
     * Returns whether a stream shard iterator expires 15 minutes after it is returned, as on AWS.
     *
     * @return {@code true} if shard iterators expire
     */
    public boolean isStreamIteratorExpiryEnabled() {
        return streamIteratorExpiryEnabled;
    }

    /**
     * Returns whether stream records, and shards after they close, are kept for 24 hours as on AWS.
     *
     * @return {@code true} if the 24-hour stream retention is emulated
     */
    public boolean isStreamRetentionEnabled() {
        return streamRetentionEnabled;
    }

    /**
     * Returns the most records a DynamoDB stream of the native engine keeps across its shards.
     *
     * @return the maximum number of records kept per stream
     */
    public int getStreamMaxRecords() {
        return streamMaxRecords;
    }

    /**
     * Returns whether the transaction conflicts DynamoDB reports under contention are emulated.
     *
     * @return {@code true} if transaction conflicts are emulated
     */
    public boolean isTransactionConflictsEnabled() {
        return transactionConflictsEnabled;
    }

    /**
     * Returns whether the operations AWS answers in a new attribute order on each call do the same.
     *
     * @return {@code true} if attributes and map keys are returned in a random order
     */
    public boolean isRandomizeAttributeOrder() {
        return randomizeAttributeOrder;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_SERVICES_DYNAMODB_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_SERVICES_DYNAMODB_VECTOR_INDEX_ALLOCATION_SECONDS", String.valueOf(vectorIndexAllocationSeconds));
            container.withEnv("FLOCI_SERVICES_DYNAMODB_VECTOR_INDEX_BACKFILL_SECONDS", String.valueOf(vectorIndexBackfillSeconds));
            container.withEnv("FLOCI_SERVICES_DYNAMODB_BACKEND", backend);

            if (localEndpoint != null) {
                container.withEnv("FLOCI_SERVICES_DYNAMODB_LOCAL_ENDPOINT", localEndpoint);
            }

            container.withEnv("FLOCI_SERVICES_DYNAMODB_LOCAL_CONNECT_TIMEOUT_SECONDS", String.valueOf(localConnectTimeoutSeconds));
            container.withEnv("FLOCI_SERVICES_DYNAMODB_LOCAL_REQUEST_TIMEOUT_SECONDS", String.valueOf(localRequestTimeoutSeconds));
            container.withEnv("FLOCI_SERVICES_DYNAMODB_LATEST_RESTORABLE_LAG_SECONDS", String.valueOf(latestRestorableLagSeconds));
            container.withEnv("FLOCI_SERVICES_DYNAMODB_STREAM_SHARD_COUNT", String.valueOf(streamShardCount));
            container.withEnv("FLOCI_SERVICES_DYNAMODB_STREAM_SHARD_ROLLOVER_SECONDS", String.valueOf(streamShardRolloverSeconds));
            container.withEnv("FLOCI_SERVICES_DYNAMODB_STREAM_ITERATOR_EXPIRY_ENABLED", String.valueOf(streamIteratorExpiryEnabled));
            container.withEnv("FLOCI_SERVICES_DYNAMODB_STREAM_RETENTION_ENABLED", String.valueOf(streamRetentionEnabled));
            container.withEnv("FLOCI_SERVICES_DYNAMODB_STREAM_MAX_RECORDS", String.valueOf(streamMaxRecords));
            container.withEnv("FLOCI_SERVICES_DYNAMODB_TRANSACTION_CONFLICTS_ENABLED", String.valueOf(transactionConflictsEnabled));
            container.withEnv("FLOCI_SERVICES_DYNAMODB_RANDOMIZE_ATTRIBUTE_ORDER", String.valueOf(randomizeAttributeOrder));
        }
    }

    /**
     * Builder for {@link DynamoDbConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, DynamoDbConfig> {

        private int vectorIndexAllocationSeconds = DEFAULT_VECTOR_INDEX_ALLOCATION_SECONDS;
        private int vectorIndexBackfillSeconds = DEFAULT_VECTOR_INDEX_BACKFILL_SECONDS;
        private String backend = DEFAULT_BACKEND;
        private String localEndpoint;
        private int localConnectTimeoutSeconds = DEFAULT_LOCAL_CONNECT_TIMEOUT_SECONDS;
        private int localRequestTimeoutSeconds = DEFAULT_LOCAL_REQUEST_TIMEOUT_SECONDS;
        private int latestRestorableLagSeconds = DEFAULT_LATEST_RESTORABLE_LAG_SECONDS;
        private int streamShardCount = DEFAULT_STREAM_SHARD_COUNT;
        private long streamShardRolloverSeconds = DEFAULT_STREAM_SHARD_ROLLOVER_SECONDS;
        private boolean streamIteratorExpiryEnabled = DEFAULT_STREAM_ITERATOR_EXPIRY_ENABLED;
        private boolean streamRetentionEnabled = DEFAULT_STREAM_RETENTION_ENABLED;
        private int streamMaxRecords = DEFAULT_STREAM_MAX_RECORDS;
        private boolean transactionConflictsEnabled = DEFAULT_TRANSACTION_CONFLICTS_ENABLED;
        private boolean randomizeAttributeOrder = DEFAULT_RANDOMIZE_ATTRIBUTE_ORDER;

        private Builder() {
            // Allow instantiation only via DynamoDbConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link DynamoDbConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(DynamoDbConfig instance) {
            super(instance);
            this.vectorIndexAllocationSeconds = instance.getVectorIndexAllocationSeconds();
            this.vectorIndexBackfillSeconds = instance.getVectorIndexBackfillSeconds();
            this.backend = instance.getBackend();
            this.localEndpoint = instance.getLocalEndpoint().orElse(null);
            this.localConnectTimeoutSeconds = instance.getLocalConnectTimeoutSeconds();
            this.localRequestTimeoutSeconds = instance.getLocalRequestTimeoutSeconds();
            this.latestRestorableLagSeconds = instance.getLatestRestorableLagSeconds();
            this.streamShardCount = instance.getStreamShardCount();
            this.streamShardRolloverSeconds = instance.getStreamShardRolloverSeconds();
            this.streamIteratorExpiryEnabled = instance.isStreamIteratorExpiryEnabled();
            this.streamRetentionEnabled = instance.isStreamRetentionEnabled();
            this.streamMaxRecords = instance.getStreamMaxRecords();
            this.transactionConflictsEnabled = instance.isTransactionConflictsEnabled();
            this.randomizeAttributeOrder = instance.isRandomizeAttributeOrder();
        }

        /**
         * Sets the number of seconds a vector index added by UpdateTable spends in the resource allocation
         * phase.
         *
         * <p>During this phase the table reads {@code UPDATING}, the index reads {@code CREATING} with
         * {@code Backfilling} false, and a delete of that index is refused.
         *
         * @param vectorIndexAllocationSeconds the number of seconds a vector index added by UpdateTable spends in the resource allocation phase (default {@value DEFAULT_VECTOR_INDEX_ALLOCATION_SECONDS})
         * @return this builder
         */
        public Builder vectorIndexAllocationSeconds(int vectorIndexAllocationSeconds) {
            this.vectorIndexAllocationSeconds = vectorIndexAllocationSeconds;
            return this;
        }

        /**
         * Sets the number of seconds a vector index added by UpdateTable then spends backfilling.
         *
         * <p>During this phase the table reads {@code ACTIVE} and the index reads {@code CREATING} with
         * {@code Backfilling} true. A vector index created by CreateTable skips both phases and is
         * {@code ACTIVE} at once.
         *
         * @param vectorIndexBackfillSeconds the number of seconds a vector index added by UpdateTable then spends backfilling (default {@value DEFAULT_VECTOR_INDEX_BACKFILL_SECONDS})
         * @return this builder
         */
        public Builder vectorIndexBackfillSeconds(int vectorIndexBackfillSeconds) {
            this.vectorIndexBackfillSeconds = vectorIndexBackfillSeconds;
            return this;
        }

        /**
         * Sets the engine behind the DynamoDB API: {@code native} or {@code local}.
         *
         * <p>With {@code local}, Floci forwards requests to the DynamoDB Local instance configured via the
         * local endpoint.
         *
         * @param backend the engine behind the DynamoDB API: {@code native} or {@code local} (default {@value DEFAULT_BACKEND})
         * @return this builder
         */
        public Builder backend(String backend) {
            this.backend = backend;
            return this;
        }

        /**
         * Sets the DynamoDB Local base URL.
         *
         * <p>Required when the backend is {@code local}.
         *
         * @param localEndpoint the DynamoDB Local base URL, or {@code null} to use Floci's default
         * @return this builder
         */
        public Builder localEndpoint(String localEndpoint) {
            this.localEndpoint = localEndpoint;
            return this;
        }

        /**
         * Sets the connect timeout in seconds for requests to the DynamoDB Local backend.
         *
         * @param localConnectTimeoutSeconds the connect timeout in seconds for requests to the DynamoDB Local backend (default {@value DEFAULT_LOCAL_CONNECT_TIMEOUT_SECONDS})
         * @return this builder
         */
        public Builder localConnectTimeoutSeconds(int localConnectTimeoutSeconds) {
            this.localConnectTimeoutSeconds = localConnectTimeoutSeconds;
            return this;
        }

        /**
         * Sets the request timeout in seconds for requests to the DynamoDB Local backend.
         *
         * @param localRequestTimeoutSeconds the request timeout in seconds for requests to the DynamoDB Local backend (default {@value DEFAULT_LOCAL_REQUEST_TIMEOUT_SECONDS})
         * @return this builder
         */
        public Builder localRequestTimeoutSeconds(int localRequestTimeoutSeconds) {
            this.localRequestTimeoutSeconds = localRequestTimeoutSeconds;
            return this;
        }

        /**
         * Sets the time, in seconds, the {@code LatestRestorableDateTime} of point-in-time recovery trails the current time.
         *
         * <p>AWS keeps it about five minutes behind.
         *
         * @param latestRestorableLagSeconds the time, in seconds, the {@code LatestRestorableDateTime} of point-in-time recovery trails the current time (default {@value DEFAULT_LATEST_RESTORABLE_LAG_SECONDS})
         * @return this builder
         */
        public Builder latestRestorableLagSeconds(int latestRestorableLagSeconds) {
            this.latestRestorableLagSeconds = latestRestorableLagSeconds;
            return this;
        }

        /**
         * Sets the number of open shards in each DynamoDB stream of the native engine. An item's changes always go to
         * the shard its partition key picks, so they stay in order. AWS gives each table partition a shard of its own.
         *
         * @param streamShardCount the number of open shards per stream (default {@value DEFAULT_STREAM_SHARD_COUNT})
         * @return this builder
         */
        public Builder streamShardCount(int streamShardCount) {
            this.streamShardCount = streamShardCount;
            return this;
        }

        /**
         * Sets the seconds a stream shard of the native engine stays open before it closes and a child shard, which
         * names it as its parent, takes its keys. {@code 0} keeps shards open until the stream is disabled.
         *
         * @param streamShardRolloverSeconds the shard rollover interval in seconds (default {@value DEFAULT_STREAM_SHARD_ROLLOVER_SECONDS})
         * @return this builder
         */
        public Builder streamShardRolloverSeconds(long streamShardRolloverSeconds) {
            this.streamShardRolloverSeconds = streamShardRolloverSeconds;
            return this;
        }

        /**
         * Sets whether a stream shard iterator expires 15 minutes after it is returned, as AWS does.
         *
         * @param streamIteratorExpiryEnabled {@code true} to expire shard iterators (default {@value DEFAULT_STREAM_ITERATOR_EXPIRY_ENABLED})
         * @return this builder
         */
        public Builder streamIteratorExpiryEnabled(boolean streamIteratorExpiryEnabled) {
            this.streamIteratorExpiryEnabled = streamIteratorExpiryEnabled;
            return this;
        }

        /**
         * Sets whether stream records, and shards after they close, are kept for 24 hours as AWS does, and a shard
         * iterator for a sequence number the shard no longer holds or never held is refused.
         *
         * @param streamRetentionEnabled {@code true} to emulate the 24-hour stream retention (default {@value DEFAULT_STREAM_RETENTION_ENABLED})
         * @return this builder
         */
        public Builder streamRetentionEnabled(boolean streamRetentionEnabled) {
            this.streamRetentionEnabled = streamRetentionEnabled;
            return this;
        }

        /**
         * Sets the most records a DynamoDB stream of the native engine keeps across its shards; the oldest goes
         * first. AWS limits a stream by age rather than by count, so raise this when a consumer can fall far behind.
         *
         * @param streamMaxRecords the maximum number of records kept per stream (default {@value DEFAULT_STREAM_MAX_RECORDS})
         * @return this builder
         */
        public Builder streamMaxRecords(int streamMaxRecords) {
            this.streamMaxRecords = streamMaxRecords;
            return this;
        }

        /**
         * Sets whether the transaction conflicts DynamoDB reports under contention are emulated: a
         * TransactWriteItems keeps its items busy for a few milliseconds, so a PutItem, UpdateItem or DeleteItem on one
         * fails with TransactionConflictException and another TransactWriteItems or a TransactGetItems is cancelled
         * with TransactionConflict. When off, overlapping transactions serialize instead. Native backend only.
         *
         * @param transactionConflictsEnabled {@code true} to emulate transaction conflicts (default {@value DEFAULT_TRANSACTION_CONFLICTS_ENABLED})
         * @return this builder
         */
        public Builder transactionConflictsEnabled(boolean transactionConflictsEnabled) {
            this.transactionConflictsEnabled = transactionConflictsEnabled;
            return this;
        }

        /**
         * Sets whether the operations that AWS answers in a new order on each call do the same: the ReturnValues of
         * PutItem, UpdateItem and DeleteItem, the Item of a failed condition check, TransactGetItems and the Item of a
         * TransactWriteItems cancellation reason. Map keys and top-level attributes come back shuffled; {@code false}
         * keeps the stored order. Native backend only.
         *
         * @param randomizeAttributeOrder {@code true} to return attributes and map keys in a random order (default {@value DEFAULT_RANDOMIZE_ATTRIBUTE_ORDER})
         * @return this builder
         */
        public Builder randomizeAttributeOrder(boolean randomizeAttributeOrder) {
            this.randomizeAttributeOrder = randomizeAttributeOrder;
            return this;
        }

        /**
         * Creates an immutable {@link DynamoDbConfig} from this builder.
         *
         * @return the DynamoDB configuration
         */
        @Override
        public DynamoDbConfig build() {
            return new DynamoDbConfig(this);
        }
    }
}
