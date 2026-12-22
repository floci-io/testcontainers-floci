package io.floci.testcontainers.config.services;

import org.testcontainers.containers.Container;

import java.util.Locale;
import java.util.Optional;

/**
 * Configuration for Aurora DSQL-specific container settings.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * DsqlConfig config = DsqlConfig.builder()
 *     .image("postgres:16")
 *     .build();
 * }</pre>
 */
public class DsqlConfig extends AbstractServiceConfig<DsqlConfig.Builder> {

    private static final boolean DEFAULT_MOCK = false;
    private static final int DEFAULT_PORT = 5432;
    private static final String DEFAULT_ENDPOINT_SUFFIX = "localhost.floci.io";
    private static final String DEFAULT_IMAGE = "postgres:16-alpine";
    private static final Backend DEFAULT_BACKEND = Backend.DOCKER;
    private static final int DEFAULT_EXTERNAL_PORT = 5432;
    private static final String DEFAULT_EXTERNAL_DATABASE = "postgres";
    private static final String DEFAULT_EXTERNAL_USERNAME = "postgres";

    private final boolean mock;
    private final int port;
    private final String endpointSuffix;
    private final String image;
    private final String dockerNetwork;
    private final Backend backend;
    private final String externalHost;
    private final int externalPort;
    private final String externalDatabase;
    private final String externalUsername;
    private final String externalPassword;

    private DsqlConfig(Builder builder) {
        super(builder);
        this.mock = builder.mock;
        this.port = builder.port;
        this.endpointSuffix = builder.endpointSuffix;
        this.image = builder.image;
        this.dockerNetwork = builder.dockerNetwork;
        this.backend = builder.backend;
        this.externalHost = builder.externalHost;
        this.externalPort = builder.externalPort;
        this.externalDatabase = builder.externalDatabase;
        this.externalUsername = builder.externalUsername;
        this.externalPassword = builder.externalPassword;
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
     * Returns whether clusters are mocked: they have no database and are {@code ACTIVE} at once, without Docker.
     *
     * @return whether clusters are mocked: they have no database and are {@code ACTIVE} at once, without Docker
     */
    public boolean isMock() {
        return mock;
    }

    /**
     * Returns the port inside the container every cluster endpoint is served on.
     *
     * <p>As on AWS, where a DSQL endpoint is always reached on 5432. Clients connect to {@code <id>.dsql.<region>.<endpoint-suffix>} with TLS, and the server name they send picks the cluster. The port is exposed on the container while DSQL is enabled and not mocked; use {@code getMappedPort(port)} to reach it.
     *
     * @return the port inside the container every cluster endpoint is served on
     */
    public int getPort() {
        return port;
    }

    /**
     * Returns the domain cluster endpoints are named under, {@code <id>.dsql.<region>.<suffix>}.
     *
     * <p>The default resolves to the loopback address on the host and to Floci inside its Docker network, so an endpoint works unchanged in both.
     *
     * @return the domain cluster endpoints are named under, {@code <id>.dsql.<region>.<suffix>}
     */
    public String getEndpointSuffix() {
        return endpointSuffix;
    }

    /**
     * Returns the PostgreSQL image each cluster's database runs in.
     *
     * <p>DSQL is PostgreSQL 16 compatible.
     *
     * @return the PostgreSQL image each cluster's database runs in
     */
    public String getImage() {
        return image;
    }

    /**
     * Returns the Docker network the database containers join.
     *
     * <p>Floci uses its own network while unset.
     *
     * @return the Docker network the database containers join, or empty to keep Floci's default
     */
    public Optional<String> getDockerNetwork() {
        return Optional.ofNullable(dockerNetwork);
    }

    /**
     * Returns where cluster databases live.
     *
     * @return the backend of cluster databases
     */
    public Backend getBackend() {
        return backend;
    }

    /**
     * Returns the host of the PostgreSQL server of the {@code external} backend.
     *
     * @return the host of the external PostgreSQL server, or {@link Optional#empty()} if not configured
     */
    public Optional<String> getExternalHost() {
        return Optional.ofNullable(externalHost);
    }

    /**
     * Returns the port of the PostgreSQL server of the {@code external} backend.
     *
     * @return the port of the external PostgreSQL server
     */
    public int getExternalPort() {
        return externalPort;
    }

    /**
     * Returns the maintenance database Floci connects to on the external PostgreSQL server.
     *
     * @return the maintenance database of the external PostgreSQL server
     */
    public String getExternalDatabase() {
        return externalDatabase;
    }

    /**
     * Returns the role Floci connects to the external PostgreSQL server as.
     *
     * @return the role Floci connects as
     */
    public String getExternalUsername() {
        return externalUsername;
    }

    /**
     * Returns the password of the role Floci connects to the external PostgreSQL server as.
     *
     * @return the password of the external PostgreSQL role, or {@link Optional#empty()} if not configured
     */
    public Optional<String> getExternalPassword() {
        return Optional.ofNullable(externalPassword);
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_SERVICES_DSQL_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_SERVICES_DSQL_MOCK", String.valueOf(mock));
            container.withEnv("FLOCI_SERVICES_DSQL_PORT", String.valueOf(port));
            container.withEnv("FLOCI_SERVICES_DSQL_ENDPOINT_SUFFIX", endpointSuffix);
            container.withEnv("FLOCI_SERVICES_DSQL_IMAGE", image);

            if (dockerNetwork != null) {
                container.withEnv("FLOCI_SERVICES_DSQL_DOCKER_NETWORK", dockerNetwork);
            }
            container.withEnv("FLOCI_SERVICES_DSQL_BACKEND", backend.name().toLowerCase(Locale.ROOT));
            if (externalHost != null) {
                container.withEnv("FLOCI_SERVICES_DSQL_EXTERNAL_HOST", externalHost);
            }
            container.withEnv("FLOCI_SERVICES_DSQL_EXTERNAL_PORT", String.valueOf(externalPort));
            container.withEnv("FLOCI_SERVICES_DSQL_EXTERNAL_DATABASE", externalDatabase);
            container.withEnv("FLOCI_SERVICES_DSQL_EXTERNAL_USERNAME", externalUsername);
            if (externalPassword != null) {
                container.withEnv("FLOCI_SERVICES_DSQL_EXTERNAL_PASSWORD", externalPassword);
            }
        }
    }

    /**
     * Exposes the cluster endpoint port while enabled and not mocked, so that clients outside the container can
     * connect to the clusters' databases via its mapped port.
     */
    @Override
    public void applyExposedPortsToContainer(Container<?> container) {
        if (isEnabled() && !mock) {
            container.addExposedPorts(port);
        }
    }

    /**
     * Returns {@code true} while enabled, not mocked and on the {@link Backend#DOCKER docker} backend, since then
     * each cluster's database runs in a PostgreSQL container.
     */
    @Override
    public boolean requiresDockerSocket() {
        return isEnabled() && !mock && backend == Backend.DOCKER;
    }

    /**
     * Where cluster databases live, see {@link Builder#backend(Backend)}.
     */
    public enum Backend {
        /** A PostgreSQL container per cluster. */
        DOCKER,
        /** One PostgreSQL server that already runs, see {@link Builder#externalHost(String)}. */
        EXTERNAL
    }

    /**
     * Builder for {@link DsqlConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, DsqlConfig> {

        private boolean mock = DEFAULT_MOCK;
        private int port = DEFAULT_PORT;
        private String endpointSuffix = DEFAULT_ENDPOINT_SUFFIX;
        private String image = DEFAULT_IMAGE;
        private String dockerNetwork;
        private Backend backend = DEFAULT_BACKEND;
        private String externalHost;
        private int externalPort = DEFAULT_EXTERNAL_PORT;
        private String externalDatabase = DEFAULT_EXTERNAL_DATABASE;
        private String externalUsername = DEFAULT_EXTERNAL_USERNAME;
        private String externalPassword;

        private Builder() {
            // Allow instantiation only via DsqlConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link DsqlConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(DsqlConfig instance) {
            super(instance);
            this.mock = instance.isMock();
            this.port = instance.getPort();
            this.endpointSuffix = instance.getEndpointSuffix();
            this.image = instance.getImage();
            this.dockerNetwork = instance.getDockerNetwork().orElse(null);
            this.backend = instance.getBackend();
            this.externalHost = instance.getExternalHost().orElse(null);
            this.externalPort = instance.getExternalPort();
            this.externalDatabase = instance.getExternalDatabase();
            this.externalUsername = instance.getExternalUsername();
            this.externalPassword = instance.getExternalPassword().orElse(null);
        }

        /**
         * Sets whether clusters are mocked: they have no database and are {@code ACTIVE} at once, without Docker.
         *
         * @param mock whether clusters are mocked: they have no database and are {@code ACTIVE} at once, without Docker (default {@value DEFAULT_MOCK})
         * @return this builder
         */
        public Builder mock(boolean mock) {
            this.mock = mock;
            return this;
        }

        /**
         * Sets the port inside the container every cluster endpoint is served on.
         *
         * <p>As on AWS, where a DSQL endpoint is always reached on 5432. Clients connect to {@code <id>.dsql.<region>.<endpoint-suffix>} with TLS, and the server name they send picks the cluster. The port is exposed on the container while DSQL is enabled and not mocked; use {@code getMappedPort(port)} to reach it.
         *
         * @param port the port inside the container every cluster endpoint is served on (default {@value DEFAULT_PORT})
         * @return this builder
         */
        public Builder port(int port) {
            this.port = port;
            return this;
        }

        /**
         * Sets the domain cluster endpoints are named under, {@code <id>.dsql.<region>.<suffix>}.
         *
         * <p>The default resolves to the loopback address on the host and to Floci inside its Docker network, so an endpoint works unchanged in both.
         *
         * @param endpointSuffix the domain cluster endpoints are named under, {@code <id>.dsql.<region>.<suffix>} (default {@value DEFAULT_ENDPOINT_SUFFIX})
         * @return this builder
         */
        public Builder endpointSuffix(String endpointSuffix) {
            this.endpointSuffix = endpointSuffix;
            return this;
        }

        /**
         * Sets the PostgreSQL image each cluster's database runs in.
         *
         * <p>DSQL is PostgreSQL 16 compatible.
         *
         * @param image the PostgreSQL image each cluster's database runs in (default {@value DEFAULT_IMAGE})
         * @return this builder
         */
        public Builder image(String image) {
            this.image = image;
            return this;
        }

        /**
         * Sets the Docker network the database containers join.
         *
         * <p>Floci uses its own network while unset.
         *
         * @param dockerNetwork the Docker network the database containers join, or {@code null} to keep Floci's default
         * @return this builder
         */
        public Builder dockerNetwork(String dockerNetwork) {
            this.dockerNetwork = dockerNetwork;
            return this;
        }

        /**
         * Sets where cluster databases live: {@link Backend#DOCKER} runs a PostgreSQL container per cluster,
         * {@link Backend#EXTERNAL} uses one PostgreSQL server that already runs, set with {@link #externalHost(String)}
         * and the other {@code external*} properties. Only the {@code docker} backend needs the Docker socket.
         *
         * @param backend the backend of cluster databases (default {@link Backend#DOCKER})
         * @return this builder
         */
        public Builder backend(Backend backend) {
            this.backend = backend;
            return this;
        }

        /**
         * Sets the host of the PostgreSQL server of the {@link Backend#EXTERNAL external} backend; required with that
         * backend.
         *
         * @param externalHost the host of the external PostgreSQL server, or {@code null} to use Floci's default
         * @return this builder
         */
        public Builder externalHost(String externalHost) {
            this.externalHost = externalHost;
            return this;
        }

        /**
         * Sets the port of the PostgreSQL server of the {@link Backend#EXTERNAL external} backend.
         *
         * @param externalPort the port of the external PostgreSQL server (default {@value DEFAULT_EXTERNAL_PORT})
         * @return this builder
         */
        public Builder externalPort(int externalPort) {
            this.externalPort = externalPort;
            return this;
        }

        /**
         * Sets the maintenance database Floci connects to on the external PostgreSQL server in order to create, and
         * later drop, each cluster's own database and roles.
         *
         * @param externalDatabase the maintenance database of the external PostgreSQL server (default {@value DEFAULT_EXTERNAL_DATABASE})
         * @return this builder
         */
        public Builder externalDatabase(String externalDatabase) {
            this.externalDatabase = externalDatabase;
            return this;
        }

        /**
         * Sets the role Floci connects to the external PostgreSQL server as. It must be a superuser: Floci installs
         * event triggers and creates each cluster's database and roles.
         *
         * @param externalUsername the role Floci connects as (default {@value DEFAULT_EXTERNAL_USERNAME})
         * @return this builder
         */
        public Builder externalUsername(String externalUsername) {
            this.externalUsername = externalUsername;
            return this;
        }

        /**
         * Sets the password of {@link #externalUsername(String)}; none when the server trusts the connection.
         *
         * @param externalPassword the password of the external PostgreSQL role, or {@code null} to use Floci's default
         * @return this builder
         */
        public Builder externalPassword(String externalPassword) {
            this.externalPassword = externalPassword;
            return this;
        }

        /**
         * Creates an immutable {@link DsqlConfig} from this builder.
         *
         * @return the Aurora DSQL configuration
         */
        @Override
        public DsqlConfig build() {
            return new DsqlConfig(this);
        }
    }
}
