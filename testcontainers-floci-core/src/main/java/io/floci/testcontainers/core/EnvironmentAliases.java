package io.floci.testcontainers.core;

import org.testcontainers.containers.Container;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Canonical settings and the accepted spellings needed by older emulator images. */
public final class EnvironmentAliases {

    private static final Map<String, String> ALIASES = Map.of(
            "FLOCI_DOCKER_NETWORK", "FLOCI_SERVICES_DOCKER_NETWORK",
            "FLOCI_AZ_DOCKER_NETWORK", "FLOCI_AZ_SERVICES_DOCKER_NETWORK",
            "FLOCI_GCP_DOCKER_NETWORK", "FLOCI_GCP_SERVICES_DOCKER_NETWORK",
            "FLOCI_OCI_DOCKER_NETWORK", "FLOCI_OCI_SERVICES_DOCKER_NETWORK",
            "FLOCI_DOCKER_HOST_OVERRIDE", "FLOCI_SERVICES_LAMBDA_DOCKER_HOST_OVERRIDE",
            "FLOCI_AZ_DOCKER_HOST_OVERRIDE", "FLOCI_AZ_SERVICES_FUNCTIONS_DOCKER_HOST_OVERRIDE",
            "FLOCI_TLS_HTTPS_PORT", "FLOCI_TLS_AWS_HTTPS_PORT");

    private static final List<TrackedEnvironment> GENERIC_ENVIRONMENTS = new ArrayList<>();

    static Map<String, String> aliases() {
        return ALIASES;
    }

    private static final class TrackedEnvironment {
        private final WeakReference<Container<?>> target;
        private final Overrides overrides = new Overrides();

        private TrackedEnvironment(Container<?> container) {
            target = new WeakReference<>(container);
        }
    }

    private static synchronized Overrides genericOverrides(Container<?> container) {
        GENERIC_ENVIRONMENTS.removeIf(entry -> entry.target.get() == null);
        for (TrackedEnvironment entry : GENERIC_ENVIRONMENTS) {
            if (entry.target.get() == container) {
                return entry.overrides;
            }
        }
        TrackedEnvironment entry = new TrackedEnvironment(container);
        GENERIC_ENVIRONMENTS.add(entry);
        return entry.overrides;
    }

    /** Tracks only alias values, without retaining the container or its environment map. */
    static final class Overrides {
        private final Map<String, String> explicit = new HashMap<>();
        private final Map<String, String> written = new HashMap<>();

        private void reconcile(Map<String, String> environment, String canonical) {
            String legacy = legacy(canonical);
            if (legacy == null) {
                return;
            }
            String current = environment.get(canonical);
            String old = environment.get(legacy);
            if (current == null && old == null) {
                explicit.remove(canonical);
            } else if (current != null && !Objects.equals(current, written.get(canonical))) {
                explicit.put(canonical, current);
            } else if (old != null && !Objects.equals(old, written.get(legacy))) {
                explicit.put(canonical, old);
            }
        }

        void explicit(Map<String, String> environment, String canonical, String value) {
            reconcile(environment, canonical);
            explicit.put(canonical, value);
        }

        String generated(Map<String, String> environment, String canonical, String value) {
            reconcile(environment, canonical);
            return explicit.getOrDefault(canonical, value);
        }

        void remember(Map<String, String> environment, String canonical) {
            String legacy = legacy(canonical);
            if (legacy != null) {
                written.put(canonical, environment.get(canonical));
                written.put(legacy, environment.get(legacy));
            }
        }
    }

    private EnvironmentAliases() {
    }

    static String canonical(String key) {
        if (ALIASES.containsKey(key)) {
            return key;
        }
        return ALIASES.entrySet().stream().filter(entry -> entry.getValue().equals(key))
                .map(Map.Entry::getKey).findFirst().orElse(key);
    }

    static String legacy(String canonical) {
        return ALIASES.get(canonical);
    }

    /**
     * Applies a generated setting, retaining an explicit caller override of either spelling. Both spellings carry
     * the same value, so older images work without guessing their version. A null value removes the generated setting.
     *
     * @param container the configuration target
     * @param key the canonical environment variable
     * @param value the generated value, or null when no longer configured
     */
    public static void apply(Container<?> container, String key, String value) {
        if (container instanceof AbstractFlociContainer<?> floci) {
            floci.applyGeneratedEnvironment(key, value);
        } else {
            String canonical = canonical(key);
            String legacy = legacy(canonical);
            Overrides overrides = genericOverrides(container);
            String effective = overrides.generated(container.getEnvMap(), canonical, value);
            if (effective == null) {
                container.getEnvMap().remove(canonical);
                if (legacy != null) {
                    container.getEnvMap().remove(legacy);
                }
            } else {
                container.withEnv(canonical, effective);
                if (legacy != null) {
                    container.withEnv(legacy, effective);
                }
            }
            overrides.remember(container.getEnvMap(), canonical);
        }
    }
}
