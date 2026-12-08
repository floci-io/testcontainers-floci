package io.floci.testcontainers.oci.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for OCI Object Storage of Floci OCI.
 *
 * <p>Buckets and objects are served under {@code /n/{namespace}/b/...}; the namespace is the one configured via {@code FlociOciContainer#withNamespace(String)}.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * ObjectStorageConfig config = ObjectStorageConfig.builder()
 *     .lifecycleSweepIntervalSeconds(5)
 *     .build();
 * }</pre>
 */
public class ObjectStorageConfig extends AbstractServiceConfig<ObjectStorageConfig.Builder> {

    private static final long DEFAULT_LIFECYCLE_SWEEP_INTERVAL_SECONDS = 60;

    private final long lifecycleSweepIntervalSeconds;

    private ObjectStorageConfig(Builder builder) {
        super(builder);
        this.lifecycleSweepIntervalSeconds = builder.lifecycleSweepIntervalSeconds;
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
     * Returns how often Floci OCI applies the buckets' object lifecycle policies (e.g. deleting or archiving
     * objects past their age).
     *
     * @return the interval in seconds
     */
    public long getLifecycleSweepIntervalSeconds() {
        return lifecycleSweepIntervalSeconds;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_OCI_SERVICES_OBJECTSTORAGE_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_OCI_SERVICES_OBJECTSTORAGE_LIFECYCLE_SWEEP_INTERVAL_SECONDS",
                    String.valueOf(lifecycleSweepIntervalSeconds));
        }
    }

    /**
     * Builder for {@link ObjectStorageConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, ObjectStorageConfig> {

        private long lifecycleSweepIntervalSeconds = DEFAULT_LIFECYCLE_SWEEP_INTERVAL_SECONDS;

        private Builder() {
            // Allow instantiation only via ObjectStorageConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link ObjectStorageConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(ObjectStorageConfig instance) {
            super(instance);
            this.lifecycleSweepIntervalSeconds = instance.lifecycleSweepIntervalSeconds;
        }

        /**
         * Sets how often Floci OCI applies the buckets' object lifecycle policies (e.g. deleting or archiving objects
         * past their age). Lower it to see lifecycle rules take effect quickly in tests.
         *
         * @param lifecycleSweepIntervalSeconds the interval in seconds (default
         *                                      {@value DEFAULT_LIFECYCLE_SWEEP_INTERVAL_SECONDS})
         * @return this builder
         */
        public Builder lifecycleSweepIntervalSeconds(long lifecycleSweepIntervalSeconds) {
            this.lifecycleSweepIntervalSeconds = lifecycleSweepIntervalSeconds;
            return this;
        }

        /**
         * Creates an immutable {@link ObjectStorageConfig} from this builder.
         *
         * @return the OCI Object Storage configuration
         */
        @Override
        public ObjectStorageConfig build() {
            return new ObjectStorageConfig(this);
        }
    }
}
