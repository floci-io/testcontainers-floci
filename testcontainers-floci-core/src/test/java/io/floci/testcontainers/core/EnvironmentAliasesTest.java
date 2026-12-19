package io.floci.testcontainers.core;

import org.junit.jupiter.api.Test;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.ObjectMapper;
import org.testcontainers.shaded.com.fasterxml.jackson.core.type.TypeReference;
import org.testcontainers.containers.GenericContainer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class EnvironmentAliasesTest {

    @Test
    void generatedMapsMatchThePinnedAliasContractAndKeepCallerOverrides() throws Exception {
        Path root = Path.of("").toAbsolutePath();
        while (!Files.exists(root.resolve("contract/configuration-aliases.json"))) {
            root = root.getParent();
        }
        ObjectMapper mapper = new ObjectMapper();
        Map<String, String> expected = mapper.convertValue(
                mapper.readTree(Files.readString(root.resolve("contract/configuration-aliases.json"))).get("aliases"),
                new TypeReference<Map<String, String>>() { });
        assertThat(EnvironmentAliases.aliases()).containsExactlyInAnyOrderEntriesOf(expected);
        for (Map.Entry<String, String> pair : expected.entrySet()) {
            String canonical = pair.getKey();
            String legacy = pair.getValue();
            assertThat(EnvironmentAliases.legacy(canonical)).isEqualTo(legacy);
            try (TestFlociContainer container = new TestFlociContainer()) {
                EnvironmentAliases.apply(container, canonical, "generated");
                assertThat(container.getEnvMap()).containsEntry(canonical, "generated").containsEntry(legacy, "generated");
                container.withEnv(legacy, "caller");
                EnvironmentAliases.apply(container, canonical, "replacement");
                EnvironmentAliases.apply(container, canonical, null);
                assertThat(container.getEnvMap()).containsEntry(canonical, "caller").containsEntry(legacy, "caller");
                container.withEnv(canonical, "latest");
                assertThat(container.getEnvMap()).containsEntry(canonical, "latest").containsEntry(legacy, "latest");
            }
            try (TestFlociContainer container = new TestFlociContainer()) {
                container.withEnv(legacy, "caller");
                EnvironmentAliases.apply(container, canonical, "generated");
                assertThat(container.getEnvMap()).containsEntry(canonical, "caller").containsEntry(legacy, "caller");
            }
            try (TestFlociContainer container = new TestFlociContainer()) {
                EnvironmentAliases.apply(container, canonical, "first");
                EnvironmentAliases.apply(container, canonical, "second");
                assertThat(container.getEnvMap()).containsEntry(canonical, "second").containsEntry(legacy, "second");
                EnvironmentAliases.apply(container, canonical, null);
                assertThat(container.getEnvMap()).doesNotContainKeys(canonical, legacy);
                container.withEnv(Map.of(canonical, "canonical", legacy, "legacy"));
                assertThat(container.getEnvMap()).containsEntry(canonical, "canonical").containsEntry(legacy, "canonical");
            }
        }
    }

    @Test
    void unrelatedAndServiceSpecificKeysAreNotRenamed() {
        try (TestFlociContainer container = new TestFlociContainer()) {
            container.withEnv("FLOCI_GCP_SERVICES_GKE_DOCKER_NETWORK", "gke");
            container.withEnv("FLOCI_WRONG_DOCKER_NETWORK", "wrong");
            assertThat(container.getEnvMap()).doesNotContainKeys("FLOCI_GCP_DOCKER_NETWORK", "FLOCI_DOCKER_NETWORK");
        }
    }
    @Test
    void shouldAcceptItsOwnEnvironmentMapWithoutMutatingItDuringIteration() {
        try (TestFlociContainer container = new TestFlociContainer()) {
            container.getEnvMap().put("FLOCI_SERVICES_DOCKER_NETWORK", "caller");
            container.withEnv(container.getEnvMap());
            assertThat(container.getEnvMap()).containsEntry("FLOCI_DOCKER_NETWORK", "caller")
                    .containsEntry("FLOCI_SERVICES_DOCKER_NETWORK", "caller");
        }
    }

    @Test
    void shouldForgetExplicitValuesRemovedOrChangedThroughTheEnvironmentMap() {
        try (TestFlociContainer container = new TestFlociContainer()) {
            container.withEnv("FLOCI_TLS_HTTPS_PORT", "9443");
            container.getEnvMap().clear();
            EnvironmentAliases.apply(container, "FLOCI_TLS_HTTPS_PORT", "8443");
            assertThat(container.getEnvMap()).containsEntry("FLOCI_TLS_HTTPS_PORT", "8443");
            container.getEnvMap().put("FLOCI_TLS_AWS_HTTPS_PORT", "7443");
            EnvironmentAliases.apply(container, "FLOCI_TLS_HTTPS_PORT", "6443");
            assertThat(container.getEnvMap()).containsEntry("FLOCI_TLS_HTTPS_PORT", "7443")
                    .containsEntry("FLOCI_TLS_AWS_HTTPS_PORT", "7443");
        }
    }

    @Test
    void shouldReplaceOnlyOwnedGenericAliasesAndNoticeRawCallerChanges() {
        try (GenericContainer<?> container = new GenericContainer<>(TestFlociContainer.IMAGE_NAME)) {
            EnvironmentAliases.apply(container, "FLOCI_TLS_HTTPS_PORT", "8443");
            EnvironmentAliases.apply(container, "FLOCI_TLS_HTTPS_PORT", "7443");
            assertThat(container.getEnvMap()).containsEntry("FLOCI_TLS_HTTPS_PORT", "7443");
            container.withEnv("FLOCI_TLS_AWS_HTTPS_PORT", "9443");
            EnvironmentAliases.apply(container, "FLOCI_TLS_HTTPS_PORT", null);
            assertThat(container.getEnvMap()).containsEntry("FLOCI_TLS_HTTPS_PORT", "9443")
                    .containsEntry("FLOCI_TLS_AWS_HTTPS_PORT", "9443");
            container.getEnvMap().clear();
            EnvironmentAliases.apply(container, "FLOCI_TLS_HTTPS_PORT", null);
            assertThat(container.getEnvMap()).doesNotContainKeys("FLOCI_TLS_HTTPS_PORT", "FLOCI_TLS_AWS_HTTPS_PORT");
        }
    }

}
