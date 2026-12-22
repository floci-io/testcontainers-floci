package io.floci.testcontainers.config.services;

import io.floci.testcontainers.FlociContainer;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class LambdaConfigTest {

    @Test
    void shouldApplyDefaultLambdaConfig() {
        LambdaConfig config = LambdaConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.isEphemeral()).isFalse();
        assertThat(config.isExposeRuntimePorts()).isFalse();
        assertThat(config.getDefaultMemoryMb()).isEqualTo(128);
        assertThat(config.getDefaultTimeoutSeconds()).isEqualTo(3);
        assertThat(config.isDurableSweepEnabled()).isTrue();
        assertThat(config.getDurableSweepIntervalSeconds()).isEqualTo(1L);
        assertThat(config.getDockerNetwork()).isNull();
        assertThat(config.getRuntimeApiBasePort()).isEqualTo(12000);
        assertThat(config.getRuntimeApiMaxPort()).isEqualTo(12009);
        assertThat(config.getRuntimeApiPortsCount()).isEqualTo(10);
        assertThat(config.getPollIntervalMs()).isEqualTo(1000);
        assertThat(config.getContainerIdleTimeoutSeconds()).isEqualTo(300);
        assertThat(config.getRegionConcurrencyLimit()).isEqualTo(1000);
        assertThat(config.getUnreservedConcurrencyMin()).isEqualTo(100);
        assertThat(config.getAwsConfigPath()).isNull();
        assertThat(config.getExtraHosts()).isEmpty();
        assertThat(config.getEcrBaseUri()).isEqualTo("public.ecr.aws");
        assertThat(config.getRuntimeImages()).isEmpty();
        assertThat(config.getContainerNamePrefix()).isEmpty();
        assertThat(config.getCodeVolumePopulateConcurrency()).isEmpty();
        assertThat(config.getZipMaxEntries()).isEqualTo(100000);
        assertThat(config.getAsyncRetryDelaySeconds()).isEqualTo(60);
        assertThat(config.isHonourArchitectures()).isFalse();
        assertThat(config.getWarmPoolMaxPerFunction()).isEmpty();
        assertThat(config.getWarmPoolMaxTotal()).isEqualTo(128);
        assertThat(config.getDockerFlags()).isEmpty();
        assertThat(config.isAcceptExternalLayerArns()).isFalse();
        assertThat(config.isReconcileContainersOnStartup()).isTrue();
        assertThat(config.getInitTimeoutSeconds()).isEqualTo(10);
        assertThat(config.getContainerDrainTimeoutSeconds()).isEqualTo(15);
        assertThat(config.getReactiveS3Sync().enabled()).isTrue();
        assertThat(config.getReactiveS3Sync().async()).isFalse();
    }

    @Test
    void shouldApplyCustomLambdaConfig() {
        LambdaConfig config = LambdaConfig.builder()
                .enabled(false)
                .ephemeral(true)
                .exposeRuntimePorts(true)
                .defaultMemoryMb(256)
                .defaultTimeoutSeconds(10)
                .durableSweepEnabled(false)
                .durableSweepIntervalSeconds(5L)
                .dockerNetwork("my-network")
                .runtimeApiPortRange(9300, 50)
                .pollIntervalMs(500)
                .containerIdleTimeoutSeconds(600)
                .regionConcurrencyLimit(500)
                .unreservedConcurrencyMin(50)
                .awsConfigPath("/home/user/.aws")
                .extraHosts(java.util.List.of("host.docker.internal:host-gateway", "my-service:172.17.0.1"))
                .ecrBaseUri("123456789012.dkr.ecr.us-east-1.amazonaws.com")
                .runtimeImages(java.util.Map.of("python3.12", "registry.example/lambda-python:3.12", "provided.al2023", "registry.example/provided:al2023"))
                .containerNamePrefix("acme")
                .codeVolumePopulateConcurrency(4)
                .zipMaxEntries(500)
                .asyncRetryDelaySeconds(0)
                .honourArchitectures(true)
                .warmPoolMaxPerFunction(2)
                .warmPoolMaxTotal(8)
                .dockerFlags("--cpus=1 --memory=512m")
                .acceptExternalLayerArns(true)
                .reconcileContainersOnStartup(false)
                .initTimeoutSeconds(30)
                .containerDrainTimeoutSeconds(5)
                .reactiveS3Sync(false, true)
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.isEphemeral()).isTrue();
        assertThat(config.isExposeRuntimePorts()).isTrue();
        assertThat(config.getDefaultMemoryMb()).isEqualTo(256);
        assertThat(config.getDefaultTimeoutSeconds()).isEqualTo(10);
        assertThat(config.isDurableSweepEnabled()).isFalse();
        assertThat(config.getDurableSweepIntervalSeconds()).isEqualTo(5L);
        assertThat(config.getDockerNetwork()).isEqualTo("my-network");
        assertThat(config.getRuntimeApiBasePort()).isEqualTo(9300);
        assertThat(config.getRuntimeApiMaxPort()).isEqualTo(9349);
        assertThat(config.getRuntimeApiPortsCount()).isEqualTo(50);
        assertThat(config.getPollIntervalMs()).isEqualTo(500);
        assertThat(config.getContainerIdleTimeoutSeconds()).isEqualTo(600);
        assertThat(config.getRegionConcurrencyLimit()).isEqualTo(500);
        assertThat(config.getUnreservedConcurrencyMin()).isEqualTo(50);
        assertThat(config.getAwsConfigPath()).isEqualTo("/home/user/.aws");
        assertThat(config.getExtraHosts()).isPresent();
        assertThat(config.getExtraHosts().get())
                .containsExactly("host.docker.internal:host-gateway", "my-service:172.17.0.1");
        assertThat(config.getEcrBaseUri()).isEqualTo("123456789012.dkr.ecr.us-east-1.amazonaws.com");
        assertThat(config.getRuntimeImages()).containsExactlyInAnyOrderEntriesOf(
                java.util.Map.of("python3.12", "registry.example/lambda-python:3.12", "provided.al2023", "registry.example/provided:al2023"));
        assertThat(config.getContainerNamePrefix()).contains("acme");
        assertThat(config.getCodeVolumePopulateConcurrency()).contains(4);
        assertThat(config.getZipMaxEntries()).isEqualTo(500);
        assertThat(config.getAsyncRetryDelaySeconds()).isEqualTo(0);
        assertThat(config.isHonourArchitectures()).isTrue();
        assertThat(config.getWarmPoolMaxPerFunction()).contains(2);
        assertThat(config.getWarmPoolMaxTotal()).isEqualTo(8);
        assertThat(config.getDockerFlags()).contains("--cpus=1 --memory=512m");
        assertThat(config.isAcceptExternalLayerArns()).isTrue();
        assertThat(config.isReconcileContainersOnStartup()).isFalse();
        assertThat(config.getInitTimeoutSeconds()).isEqualTo(30);
        assertThat(config.getContainerDrainTimeoutSeconds()).isEqualTo(5);
        assertThat(config.getReactiveS3Sync().enabled()).isFalse();
        assertThat(config.getReactiveS3Sync().async()).isTrue();
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        LambdaConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_LAMBDA_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_LAMBDA_EPHEMERAL", "false")
                .containsEntry("FLOCI_SERVICES_LAMBDA_DEFAULT_MEMORY_MB", "128")
                .containsEntry("FLOCI_SERVICES_LAMBDA_DEFAULT_TIMEOUT_SECONDS", "3")
                .containsEntry("FLOCI_SERVICES_LAMBDA_DURABLE_SWEEP_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_LAMBDA_DURABLE_SWEEP_INTERVAL_SECONDS", "1")
                .containsEntry("FLOCI_SERVICES_LAMBDA_RUNTIME_API_BASE_PORT", "12000")
                .containsEntry("FLOCI_SERVICES_LAMBDA_RUNTIME_API_MAX_PORT", "12009")
                .containsEntry("FLOCI_SERVICES_LAMBDA_POLL_INTERVAL_MS", "1000")
                .containsEntry("FLOCI_SERVICES_LAMBDA_CONTAINER_IDLE_TIMEOUT_SECONDS", "300")
                .containsEntry("FLOCI_SERVICES_LAMBDA_REGION_CONCURRENCY_LIMIT", "1000")
                .containsEntry("FLOCI_SERVICES_LAMBDA_UNRESERVED_CONCURRENCY_MIN", "100")
                .containsEntry("FLOCI_SERVICES_LAMBDA_ECR_BASE_URI", "public.ecr.aws")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_RUNTIME_IMAGES__PYTHON3_12__")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_DOCKER_NETWORK")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_AWS_CONFIG_PATH")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_EXTRA_HOSTS")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_CONTAINER_NAME_PREFIX")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_CODE_VOLUME_POPULATE_CONCURRENCY")
                .containsEntry("FLOCI_SERVICES_LAMBDA_ZIP_MAX_ENTRIES", "100000")
                .containsEntry("FLOCI_SERVICES_LAMBDA_ASYNC_RETRY_DELAY_SECONDS", "60")
                .containsEntry("FLOCI_SERVICES_LAMBDA_HONOUR_ARCHITECTURES", "false")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_WARM_POOL_MAX_PER_FUNCTION")
                .containsEntry("FLOCI_SERVICES_LAMBDA_WARM_POOL_MAX_TOTAL", "128")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_DOCKER_FLAGS")
                .containsEntry("FLOCI_SERVICES_LAMBDA_ACCEPT_EXTERNAL_LAYER_ARNS", "false")
                .containsEntry("FLOCI_SERVICES_LAMBDA_RECONCILE_CONTAINERS_ON_STARTUP", "true")
                .containsEntry("FLOCI_SERVICES_LAMBDA_INIT_TIMEOUT_SECONDS", "10")
                .containsEntry("FLOCI_SERVICES_LAMBDA_CONTAINER_DRAIN_TIMEOUT_SECONDS", "15")
                .containsEntry("FLOCI_SERVICES_LAMBDA_REACTIVE_S3_SYNC_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_LAMBDA_REACTIVE_S3_SYNC_ASYNC", "false");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        LambdaConfig.builder()
                .enabled(true)
                .ephemeral(true)
                .defaultMemoryMb(256)
                .defaultTimeoutSeconds(30)
                .durableSweepEnabled(false)
                .durableSweepIntervalSeconds(5L)
                .runtimeApiPortRange(9500, 50)
                .pollIntervalMs(500)
                .containerIdleTimeoutSeconds(600)
                .regionConcurrencyLimit(500)
                .unreservedConcurrencyMin(50)
                .dockerNetwork("my-network")
                .awsConfigPath("/home/user/.aws")
                .extraHosts(java.util.List.of("host.docker.internal:host-gateway", "my-service:172.17.0.1"))
                .ecrBaseUri("123456789012.dkr.ecr.us-east-1.amazonaws.com")
                .runtimeImages(java.util.Map.of("python3.12", "registry.example/lambda-python:3.12", "provided.al2023", "registry.example/provided:al2023"))
                .containerNamePrefix("acme")
                .codeVolumePopulateConcurrency(4)
                .zipMaxEntries(500)
                .asyncRetryDelaySeconds(0)
                .honourArchitectures(true)
                .warmPoolMaxPerFunction(2)
                .warmPoolMaxTotal(8)
                .dockerFlags("--cpus=1 --memory=512m")
                .acceptExternalLayerArns(true)
                .reconcileContainersOnStartup(false)
                .initTimeoutSeconds(30)
                .containerDrainTimeoutSeconds(5)
                .reactiveS3Sync(false, true)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_LAMBDA_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_LAMBDA_DEFAULT_MEMORY_MB", "256")
                .containsEntry("FLOCI_SERVICES_LAMBDA_EPHEMERAL", "true")
                .containsEntry("FLOCI_SERVICES_LAMBDA_DEFAULT_TIMEOUT_SECONDS", "30")
                .containsEntry("FLOCI_SERVICES_LAMBDA_DURABLE_SWEEP_ENABLED", "false")
                .containsEntry("FLOCI_SERVICES_LAMBDA_DURABLE_SWEEP_INTERVAL_SECONDS", "5")
                .containsEntry("FLOCI_SERVICES_LAMBDA_RUNTIME_API_BASE_PORT", "9500")
                .containsEntry("FLOCI_SERVICES_LAMBDA_RUNTIME_API_MAX_PORT", "9549")
                .containsEntry("FLOCI_SERVICES_LAMBDA_POLL_INTERVAL_MS", "500")
                .containsEntry("FLOCI_SERVICES_LAMBDA_CONTAINER_IDLE_TIMEOUT_SECONDS", "600")
                .containsEntry("FLOCI_SERVICES_LAMBDA_REGION_CONCURRENCY_LIMIT", "500")
                .containsEntry("FLOCI_SERVICES_LAMBDA_UNRESERVED_CONCURRENCY_MIN", "50")
                .containsEntry("FLOCI_SERVICES_LAMBDA_DOCKER_NETWORK", "my-network")
                .containsEntry("FLOCI_SERVICES_LAMBDA_AWS_CONFIG_PATH", "/home/user/.aws")
                .containsEntry("FLOCI_SERVICES_LAMBDA_EXTRA_HOSTS", "host.docker.internal:host-gateway,my-service:172.17.0.1")
                .containsEntry("FLOCI_SERVICES_LAMBDA_ECR_BASE_URI", "123456789012.dkr.ecr.us-east-1.amazonaws.com")
                .containsEntry("FLOCI_SERVICES_LAMBDA_RUNTIME_IMAGES__PYTHON3_12__", "registry.example/lambda-python:3.12")
                .containsEntry("FLOCI_SERVICES_LAMBDA_RUNTIME_IMAGES__PROVIDED_AL2023__", "registry.example/provided:al2023")
                .containsEntry("FLOCI_SERVICES_LAMBDA_CONTAINER_NAME_PREFIX", "acme")
                .containsEntry("FLOCI_SERVICES_LAMBDA_CODE_VOLUME_POPULATE_CONCURRENCY", "4")
                .containsEntry("FLOCI_SERVICES_LAMBDA_ZIP_MAX_ENTRIES", "500")
                .containsEntry("FLOCI_SERVICES_LAMBDA_ASYNC_RETRY_DELAY_SECONDS", "0")
                .containsEntry("FLOCI_SERVICES_LAMBDA_HONOUR_ARCHITECTURES", "true")
                .containsEntry("FLOCI_SERVICES_LAMBDA_WARM_POOL_MAX_PER_FUNCTION", "2")
                .containsEntry("FLOCI_SERVICES_LAMBDA_WARM_POOL_MAX_TOTAL", "8")
                .containsEntry("FLOCI_SERVICES_LAMBDA_DOCKER_FLAGS", "--cpus=1 --memory=512m")
                .containsEntry("FLOCI_SERVICES_LAMBDA_ACCEPT_EXTERNAL_LAYER_ARNS", "true")
                .containsEntry("FLOCI_SERVICES_LAMBDA_RECONCILE_CONTAINERS_ON_STARTUP", "false")
                .containsEntry("FLOCI_SERVICES_LAMBDA_INIT_TIMEOUT_SECONDS", "30")
                .containsEntry("FLOCI_SERVICES_LAMBDA_CONTAINER_DRAIN_TIMEOUT_SECONDS", "5")
                .containsEntry("FLOCI_SERVICES_LAMBDA_REACTIVE_S3_SYNC_ENABLED", "false")
                .containsEntry("FLOCI_SERVICES_LAMBDA_REACTIVE_S3_SYNC_ASYNC", "true");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        LambdaConfig.builder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_LAMBDA_ENABLED", "false")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_DURABLE_SWEEP_ENABLED")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_DURABLE_SWEEP_INTERVAL_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_ZIP_MAX_ENTRIES")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_ASYNC_RETRY_DELAY_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_HONOUR_ARCHITECTURES")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_WARM_POOL_MAX_PER_FUNCTION")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_WARM_POOL_MAX_TOTAL")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_DOCKER_FLAGS")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_ACCEPT_EXTERNAL_LAYER_ARNS")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_RECONCILE_CONTAINERS_ON_STARTUP")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_INIT_TIMEOUT_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_CONTAINER_DRAIN_TIMEOUT_SECONDS")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_REACTIVE_S3_SYNC_ENABLED")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_REACTIVE_S3_SYNC_ASYNC");
    }

    @Test
    void shouldExposeLambdaRuntimeApiPortsWhenEnabled() {
        try (FlociContainer container = new FlociContainer()) {
            container.withLambdaConfig(c -> c
                    .exposeRuntimePorts(true)
                    .runtimeApiPortRange(9500, 10));

            var ports = container.getExposedPorts();
            for (int port = 9500; port < 9510; port++) {
                assertThat(ports).contains(port);
            }
        }
    }

    @Test
    void shouldNotExposeLambdaRuntimeApiPortsWhenDisabled() {
        try (FlociContainer container = new FlociContainer()) {
            container.withLambdaConfig(c -> c
                    .enabled(false)
                    .runtimeApiPortRange(9500, 10));

            assertThat(container.getEnvMap()).containsEntry("FLOCI_SERVICES_LAMBDA_ENABLED", "false");
            assertThat(container.getExposedPorts()).doesNotContain(9500);
        }
    }

    @Test
    void shouldApplyDefaultHotReloadConfig() {
        LambdaConfig config = LambdaConfig.builder().build();
        assertThat(config.getHotReload().enabled()).isFalse();
        assertThat(config.getHotReload().allowedPaths()).isEmpty();
    }

    @Test
    void shouldApplyEnabledHotReloadConfig() {
        LambdaConfig config = LambdaConfig.builder()
                .hotReload(true)
                .build();
        assertThat(config.getHotReload().enabled()).isTrue();
        assertThat(config.getHotReload().allowedPaths()).isEmpty();
    }

    @Test
    void shouldApplyHotReloadConfigWithAllowedPaths() {
        var allowedPaths = java.util.List.of("/home/user/code", "/opt/projects");
        LambdaConfig config = LambdaConfig.builder()
                .hotReload(true, allowedPaths)
                .build();
        assertThat(config.getHotReload().enabled()).isTrue();
        assertThat(config.getHotReload().allowedPaths()).isPresent();
        assertThat(config.getHotReload().allowedPaths().get()).containsExactly("/home/user/code", "/opt/projects");
    }

    @Test
    void shouldApplyHotReloadEnvVarsWithDefaultConfig() {
        GenericContainer<?> container = genericContainer();
        LambdaConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_LAMBDA_HOT_RELOAD_ENABLED", "false")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_HOT_RELOAD_ALLOWED_PATHS");
    }

    @Test
    void shouldApplyHotReloadEnvVarsWhenEnabled() {
        GenericContainer<?> container = genericContainer();
        LambdaConfig.builder()
                .hotReload(true)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_LAMBDA_HOT_RELOAD_ENABLED", "true")
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_HOT_RELOAD_ALLOWED_PATHS");
    }

    @Test
    void shouldApplyHotReloadEnvVarsWithAllowedPaths() {
        var allowedPaths = java.util.List.of("/home/user/code", "/opt/projects");
        GenericContainer<?> container = genericContainer();
        LambdaConfig.builder()
                .hotReload(true, allowedPaths)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_LAMBDA_HOT_RELOAD_ENABLED", "true")
                .containsEntry("FLOCI_SERVICES_LAMBDA_HOT_RELOAD_ALLOWED_PATHS", "/home/user/code,/opt/projects");
    }

    @Test
    void shouldNotApplyAwsConfigPathEnvVarWhenBlank() {
        GenericContainer<?> container = genericContainer();
        LambdaConfig.builder()
                .awsConfigPath("   ")
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap()).doesNotContainKey("FLOCI_SERVICES_LAMBDA_AWS_CONFIG_PATH");
    }

    @Test
    void shouldNotApplyContainerNamePrefixEnvVarWhenBlank() {
        GenericContainer<?> container = genericContainer();
        LambdaConfig.builder()
                .containerNamePrefix("   ")
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap()).doesNotContainKey("FLOCI_SERVICES_LAMBDA_CONTAINER_NAME_PREFIX");
    }

    @Test
    void shouldApplyCodeVolumePopulateConcurrencyEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        LambdaConfig.builder()
                .codeVolumePopulateConcurrency(6)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_SERVICES_LAMBDA_CODE_VOLUME_POPULATE_CONCURRENCY", "6");
    }

    @Test
    void shouldNotApplyCodeVolumePopulateConcurrencyEnvVarWhenServiceDisabled() {
        GenericContainer<?> container = genericContainer();
        LambdaConfig.builder()
                .enabled(false)
                .codeVolumePopulateConcurrency(6)
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .doesNotContainKey("FLOCI_SERVICES_LAMBDA_CODE_VOLUME_POPULATE_CONCURRENCY");
    }

    @Test
    void shouldNotApplyEmptyExtraHostsEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        LambdaConfig.builder()
                .extraHosts(java.util.List.of())
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap()).doesNotContainKey("FLOCI_SERVICES_LAMBDA_EXTRA_HOSTS");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        LambdaConfig config = LambdaConfig.builder()
                .enabled(false)
                .ephemeral(true)
                .exposeRuntimePorts(true)
                .defaultMemoryMb(256)
                .defaultTimeoutSeconds(10)
                .durableSweepEnabled(false)
                .durableSweepIntervalSeconds(5L)
                .dockerNetwork("test-network")
                .runtimeApiPortRange(9300, 5)
                .pollIntervalMs(500)
                .containerIdleTimeoutSeconds(60)
                .regionConcurrencyLimit(500)
                .unreservedConcurrencyMin(50)
                .hotReload(true)
                .awsConfigPath("/test/aws-config")
                .extraHosts(java.util.List.of("host.docker.internal:host-gateway"))
                .ecrBaseUri("123456789012.dkr.ecr.us-east-1.amazonaws.com")
                .runtimeImages(java.util.Map.of("python3.12", "registry.example/lambda-python:3.12", "provided.al2023", "registry.example/provided:al2023"))
                .containerNamePrefix("acme-prefix")
                .codeVolumePopulateConcurrency(4)
                .zipMaxEntries(500)
                .asyncRetryDelaySeconds(0)
                .honourArchitectures(true)
                .warmPoolMaxPerFunction(2)
                .warmPoolMaxTotal(8)
                .dockerFlags("--cpus=1 --memory=512m")
                .acceptExternalLayerArns(true)
                .reconcileContainersOnStartup(false)
                .initTimeoutSeconds(30)
                .containerDrainTimeoutSeconds(5)
                .reactiveS3Sync(false, true)
                .build();
        LambdaConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.isEphemeral()).isTrue();
        assertThat(copy.isExposeRuntimePorts()).isTrue();
        assertThat(copy.getDefaultMemoryMb()).isEqualTo(256);
        assertThat(copy.getDefaultTimeoutSeconds()).isEqualTo(10);
        assertThat(copy.isDurableSweepEnabled()).isFalse();
        assertThat(copy.getDurableSweepIntervalSeconds()).isEqualTo(5L);
        assertThat(copy.getDockerNetwork()).isEqualTo("test-network");
        assertThat(copy.getRuntimeApiBasePort()).isEqualTo(9300);
        assertThat(copy.getRuntimeApiPortsCount()).isEqualTo(5);
        assertThat(copy.getPollIntervalMs()).isEqualTo(500);
        assertThat(copy.getContainerIdleTimeoutSeconds()).isEqualTo(60);
        assertThat(copy.getRegionConcurrencyLimit()).isEqualTo(500);
        assertThat(copy.getUnreservedConcurrencyMin()).isEqualTo(50);
        assertThat(copy.getHotReload().enabled()).isTrue();
        assertThat(copy.getAwsConfigPath()).isEqualTo("/test/aws-config");
        assertThat(copy.getExtraHosts()).isPresent();
        assertThat(copy.getExtraHosts().get()).containsExactly("host.docker.internal:host-gateway");
        assertThat(copy.getEcrBaseUri()).isEqualTo("123456789012.dkr.ecr.us-east-1.amazonaws.com");
        assertThat(copy.getRuntimeImages()).containsExactlyInAnyOrderEntriesOf(
                java.util.Map.of("python3.12", "registry.example/lambda-python:3.12", "provided.al2023", "registry.example/provided:al2023"));
        assertThat(copy.getContainerNamePrefix()).contains("acme-prefix");
        assertThat(copy.getCodeVolumePopulateConcurrency()).contains(4);
        assertThat(copy.getZipMaxEntries()).isEqualTo(500);
        assertThat(copy.getAsyncRetryDelaySeconds()).isEqualTo(0);
        assertThat(copy.isHonourArchitectures()).isTrue();
        assertThat(copy.getWarmPoolMaxPerFunction()).contains(2);
        assertThat(copy.getWarmPoolMaxTotal()).isEqualTo(8);
        assertThat(copy.getDockerFlags()).contains("--cpus=1 --memory=512m");
        assertThat(copy.isAcceptExternalLayerArns()).isTrue();
        assertThat(copy.isReconcileContainersOnStartup()).isFalse();
        assertThat(copy.getInitTimeoutSeconds()).isEqualTo(30);
        assertThat(copy.getContainerDrainTimeoutSeconds()).isEqualTo(5);
        assertThat(copy.getReactiveS3Sync().enabled()).isFalse();
        assertThat(copy.getReactiveS3Sync().async()).isTrue();
    }

    @Test
    void shouldRequireDockerSocketWhenEnabled() {
        assertThat(LambdaConfig.builder().build().requiresDockerSocket()).isTrue();
        assertThat(LambdaConfig.builder().enabled(false).build().requiresDockerSocket()).isFalse();
    }

}
