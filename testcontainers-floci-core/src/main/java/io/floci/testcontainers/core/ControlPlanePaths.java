package io.floci.testcontainers.core;

import java.util.Objects;
import java.util.Optional;

/**
 * The HTTP paths of an emulator's control plane: health, hook-aware readiness ({@code init}), state reset and the
 * TLS certificate.
 *
 * <p>Every Floci emulator serves the same control-plane contract under {@code /_floci} ({@link #CONTRACT}). Images
 * released before the contract served some of these endpoints under a cloud-specific prefix instead, which a
 * {@link CloudDescriptor} records as its {@linkplain CloudDescriptor#getLegacyControlPlanePaths() legacy paths}.
 * Only {@link #getHealthPath() health} is required; an endpoint an image does not serve is left unset.
 */
public final class ControlPlanePaths {

    /**
     * The control-plane contract every current Floci emulator serves: {@code GET /_floci/health},
     * {@code GET /_floci/init}, {@code POST /_floci/state/reset} and {@code GET /_floci/tls-cert}.
     */
    public static final ControlPlanePaths CONTRACT = builder()
            .health("/_floci/health")
            .init("/_floci/init")
            .reset("/_floci/state/reset")
            .tlsCert("/_floci/tls-cert")
            .build();

    /**
     * One endpoint of the control plane.
     */
    public enum Endpoint {
        /** {@code GET}: answers {@code 200} once the emulator is up, {@code 503} while it reports itself down. */
        HEALTH,
        /** {@code GET}: reports the state of the startup hooks, {@code completed.ready} once they have run. */
        INIT,
        /** {@code POST}: removes every resource created so far. */
        RESET,
        /** {@code GET}: the PEM certificate HTTPS clients have to trust. */
        TLS_CERT
    }

    private final String health;
    private final String init;
    private final String reset;
    private final String tlsCert;

    private ControlPlanePaths(Builder builder) {
        this.health = Objects.requireNonNull(builder.health, "health");
        this.init = builder.init;
        this.reset = builder.reset;
        this.tlsCert = builder.tlsCert;
    }

    /**
     * Returns a new, empty {@link Builder}.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns the health path (e.g. {@code /_floci/health}).
     *
     * @return the health path
     */
    public String getHealthPath() {
        return health;
    }

    /**
     * Returns the hook-aware readiness path (e.g. {@code /_floci/init}), if the image serves one.
     *
     * @return the init path, or empty
     */
    public Optional<String> getInitPath() {
        return Optional.ofNullable(init);
    }

    /**
     * Returns the state reset path (e.g. {@code /_floci/state/reset}), if the image serves one.
     *
     * @return the reset path, or empty
     */
    public Optional<String> getResetPath() {
        return Optional.ofNullable(reset);
    }

    /**
     * Returns the TLS certificate path (e.g. {@code /_floci/tls-cert}), if the image serves one.
     *
     * @return the TLS certificate path, or empty
     */
    public Optional<String> getTlsCertPath() {
        return Optional.ofNullable(tlsCert);
    }

    /**
     * Returns the path of one endpoint, if the image serves it.
     *
     * @param endpoint the endpoint
     * @return its path, or empty
     */
    public Optional<String> path(Endpoint endpoint) {
        return switch (endpoint) {
            case HEALTH -> Optional.of(health);
            case INIT -> getInitPath();
            case RESET -> getResetPath();
            case TLS_CERT -> getTlsCertPath();
        };
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ControlPlanePaths)) {
            return false;
        }
        ControlPlanePaths that = (ControlPlanePaths) o;
        return health.equals(that.health) && Objects.equals(init, that.init) && Objects.equals(reset, that.reset)
                && Objects.equals(tlsCert, that.tlsCert);
    }

    @Override
    public int hashCode() {
        return Objects.hash(health, init, reset, tlsCert);
    }

    @Override
    public String toString() {
        return "ControlPlanePaths[health=" + health + ", init=" + init + ", reset=" + reset + ", tlsCert=" + tlsCert
                + "]";
    }

    /**
     * Builder for {@link ControlPlanePaths}. Only {@link #health(String)} is required.
     */
    public static final class Builder {

        private String health;
        private String init;
        private String reset;
        private String tlsCert;

        private Builder() {
            // Allow instantiation only via ControlPlanePaths.builder()
        }

        /**
         * Sets the health path.
         *
         * @param health the health path
         * @return this builder
         */
        public Builder health(String health) {
            this.health = health;
            return this;
        }

        /**
         * Sets the hook-aware readiness path, or {@code null} if the image serves none.
         *
         * @param init the init path
         * @return this builder
         */
        public Builder init(String init) {
            this.init = init;
            return this;
        }

        /**
         * Sets the state reset path, or {@code null} if the image serves none.
         *
         * @param reset the reset path
         * @return this builder
         */
        public Builder reset(String reset) {
            this.reset = reset;
            return this;
        }

        /**
         * Sets the TLS certificate path, or {@code null} if the image serves none.
         *
         * @param tlsCert the TLS certificate path
         * @return this builder
         */
        public Builder tlsCert(String tlsCert) {
            this.tlsCert = tlsCert;
            return this;
        }

        /**
         * Creates the immutable {@link ControlPlanePaths}.
         *
         * @return the paths
         * @throws NullPointerException if the health path is missing
         */
        public ControlPlanePaths build() {
            return new ControlPlanePaths(this);
        }
    }
}
