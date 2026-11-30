package io.floci.testcontainers.core;

import org.testcontainers.containers.ContainerLaunchException;
import org.testcontainers.containers.wait.strategy.AbstractWaitStrategy;

import java.util.Objects;

/**
 * Waits until a Floci emulator is ready via its {@link ControlPlane}: probes the {@code /_floci} contract, switches to
 * the cloud's legacy paths if the image predates it, and then waits for the given {@link ControlPlane.Readiness}.
 *
 * <p>Created by {@link AbstractFlociContainer#controlPlaneWaitStrategy(ControlPlane.Readiness)}.
 */
public final class ControlPlaneWaitStrategy extends AbstractWaitStrategy {

    private final ControlPlane controlPlane;
    private final ControlPlane.Readiness readiness;

    ControlPlaneWaitStrategy(ControlPlane controlPlane, ControlPlane.Readiness readiness) {
        this.controlPlane = Objects.requireNonNull(controlPlane, "controlPlane");
        this.readiness = Objects.requireNonNull(readiness, "readiness");
    }

    /**
     * Returns what this strategy waits for.
     *
     * @return the readiness
     */
    public ControlPlane.Readiness getReadiness() {
        return readiness;
    }

    @Override
    protected void waitUntilReady() {
        try {
            controlPlane.awaitReady(readiness, startupTimeout);
        } catch (IllegalStateException e) {
            throw new ContainerLaunchException(e.getMessage(), e);
        }
    }
}
