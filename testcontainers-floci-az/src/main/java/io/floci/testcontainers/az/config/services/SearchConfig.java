package io.floci.testcontainers.az.config.services;

import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

/**
 * Configuration for Azure AI Search of Floci Azure.
 *
 * <p>Search services ({@code Microsoft.Search/searchServices}) on ARM, and their data plane (indexes,
 * documents, queries, synonym maps, analysis) at {@code <endpoint>/<service>-search}. Queries run on an
 * Apache Solr sidecar container ("engine") that floci-az pulls and starts once a search service exists,
 * and removes when the last one is deleted.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * SearchConfig config = SearchConfig.builder()
 *     .engineImage("solr:10.1.0-slim")
 *     .engineHeap("512m")
 *     .engineStartTimeoutSeconds(300)
 *     .build();
 * }</pre>
 */
public class SearchConfig extends AbstractServiceConfig<SearchConfig.Builder> {

    private static final boolean DEFAULT_ENGINE_ENABLED = true;
    private static final String DEFAULT_ENGINE_IMAGE = "solr:10.1.0-slim";
    private static final String DEFAULT_ENGINE_HEAP = "256m";
    private static final int DEFAULT_ENGINE_START_TIMEOUT_SECONDS = 120;

    private final boolean engineEnabled;
    private final String engineImage;
    private final String engineHeap;
    private final int engineStartTimeoutSeconds;

    private SearchConfig(Builder builder) {
        super(builder);
        this.engineEnabled = builder.engineEnabled;
        this.engineImage = builder.engineImage;
        this.engineHeap = builder.engineHeap;
        this.engineStartTimeoutSeconds = builder.engineStartTimeoutSeconds;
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
     * Returns whether the Solr sidecar that runs the queries is used. When {@code false}, Solr is never
     * pulled or started, and the query endpoints answer {@code 503}.
     *
     * @return {@code true} if the Solr engine is enabled
     */
    public boolean isEngineEnabled() {
        return engineEnabled;
    }

    /**
     * Returns the Docker image of the Solr sidecar.
     *
     * @return the Docker image
     */
    public String getEngineImage() {
        return engineImage;
    }

    /**
     * Returns the JVM heap of the Solr sidecar, in the format {@code SOLR_HEAP} takes (e.g. {@code 256m}).
     *
     * @return the JVM heap
     */
    public String getEngineHeap() {
        return engineHeap;
    }

    /**
     * Returns how long a query waits for the Solr sidecar to be pulled and started before it answers
     * {@code 503}, in seconds.
     *
     * @return the start timeout in seconds
     */
    public int getEngineStartTimeoutSeconds() {
        return engineStartTimeoutSeconds;
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_AZ_SERVICES_SEARCH_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_AZ_SERVICES_SEARCH_ENGINE_ENABLED", String.valueOf(engineEnabled));
            container.withEnv("FLOCI_AZ_SERVICES_SEARCH_ENGINE_IMAGE", engineImage);
            container.withEnv("FLOCI_AZ_SERVICES_SEARCH_ENGINE_HEAP", engineHeap);
            container.withEnv("FLOCI_AZ_SERVICES_SEARCH_ENGINE_START_TIMEOUT_SECONDS",
                    String.valueOf(engineStartTimeoutSeconds));
        }
    }

    @Override
    public boolean requiresDockerSocket() {
        return isEnabled() && engineEnabled;
    }

    /**
     * Builder for {@link SearchConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, SearchConfig> {

        private boolean engineEnabled = DEFAULT_ENGINE_ENABLED;
        private String engineImage = DEFAULT_ENGINE_IMAGE;
        private String engineHeap = DEFAULT_ENGINE_HEAP;
        private int engineStartTimeoutSeconds = DEFAULT_ENGINE_START_TIMEOUT_SECONDS;

        private Builder() {
            // Allow instantiation only via SearchConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link SearchConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(SearchConfig instance) {
            super(instance);
            this.engineEnabled = instance.engineEnabled;
            this.engineImage = instance.engineImage;
            this.engineHeap = instance.engineHeap;
            this.engineStartTimeoutSeconds = instance.engineStartTimeoutSeconds;
        }

        /**
         * Sets whether the Solr sidecar that runs the queries is used. When {@code false}, Solr is never
         * pulled or started (no Docker socket is needed), and the query endpoints answer {@code 503}; the
         * management plane and index management keep working.
         *
         * @param engineEnabled whether the Solr engine is enabled (default {@value DEFAULT_ENGINE_ENABLED})
         * @return this builder
         */
        public Builder engineEnabled(boolean engineEnabled) {
            this.engineEnabled = engineEnabled;
            return this;
        }

        /**
         * Sets the Docker image of the Solr sidecar.
         *
         * @param engineImage the Docker image (default {@value DEFAULT_ENGINE_IMAGE})
         * @return this builder
         */
        public Builder engineImage(String engineImage) {
            this.engineImage = engineImage;
            return this;
        }

        /**
         * Sets the JVM heap of the Solr sidecar, in the format {@code SOLR_HEAP} takes (e.g. {@code 512m}).
         *
         * @param engineHeap the JVM heap (default {@value DEFAULT_ENGINE_HEAP})
         * @return this builder
         */
        public Builder engineHeap(String engineHeap) {
            this.engineHeap = engineHeap;
            return this;
        }

        /**
         * Sets how long a query waits for the Solr sidecar to be pulled and started before it answers
         * {@code 503}, in seconds.
         *
         * @param engineStartTimeoutSeconds the start timeout in seconds
         *                                  (default {@value DEFAULT_ENGINE_START_TIMEOUT_SECONDS})
         * @return this builder
         */
        public Builder engineStartTimeoutSeconds(int engineStartTimeoutSeconds) {
            this.engineStartTimeoutSeconds = engineStartTimeoutSeconds;
            return this;
        }

        /**
         * Creates an immutable {@link SearchConfig} from this builder.
         *
         * @return the Search configuration
         */
        @Override
        public SearchConfig build() {
            return new SearchConfig(this);
        }
    }
}
