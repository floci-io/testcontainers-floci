package io.floci.testcontainers.core;

import org.testcontainers.containers.Container;

import java.util.Map;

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
            if (value == null) {
                container.getEnvMap().remove(canonical);
                if (legacy != null) {
                    container.getEnvMap().remove(legacy);
                }
            } else {
                container.withEnv(canonical, value);
                if (legacy != null) {
                    container.withEnv(legacy, value);
                }
            }
        }
    }
}
