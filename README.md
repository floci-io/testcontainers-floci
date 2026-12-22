<p align="center">
  <img src="https://raw.githubusercontent.com/floci-io/.github/main/floci.svg#gh-light-mode-only" alt="Floci" width="500" />
  <img src="https://github.com/user-attachments/assets/edfff8b3-926c-471e-9549-77fb90a21b49#gh-dark-mode-only" alt="Floci" width="500" />
</p>

<p align="center">
  <strong>Any Cloud. Locally.</strong><br />
  Light, fluffy, and always free: Testcontainers for Java<br />
  No account. No auth token. No feature gates.
</p>

<p align="center">
  <a href="https://central.sonatype.com/artifact/io.floci/testcontainers-floci"><img src="https://img.shields.io/maven-central/v/io.floci/testcontainers-floci?label=maven%20central&color=blue" alt="Maven Central"></a>
  <a href="https://github.com/floci-io/testcontainers-floci/actions/workflows/ci.yml"><img src="https://github.com/floci-io/testcontainers-floci/actions/workflows/ci.yml/badge.svg?branch=main" alt="CI"></a>
  <a href="https://opensource.org/licenses/MIT"><img src="https://img.shields.io/badge/license-MIT-green" alt="License: MIT"></a>
  <a href="https://github.com/floci-io/testcontainers-floci/stargazers"><img src="https://img.shields.io/github/stars/floci-io/testcontainers-floci?style=flat" alt="GitHub Stars"></a>
</p>

<p align="center">
  <a href="#quick-start">Quick Start</a> ·
  <a href="#service-configuration">Configuration</a> ·
  <a href="#the-floci-emulators">Emulators</a> ·
  <a href="https://floci.io/floci/testcontainers/java/">Docs</a>
</p>

---

## What is this?

[Testcontainers](https://testcontainers.com/) modules for [Floci](https://github.com/floci-io), the free, open-source
local cloud emulators. Each module starts a Floci emulator container for your integration tests and gives you an
endpoint and credentials to point the cloud SDK at, plus a typed, per-service configuration API over the emulator's
environment variables. No cloud account, no auth token.

| Module                                                                          | Description                                                          |
|---------------------------------------------------------------------------------|----------------------------------------------------------------------|
| [`testcontainers-floci-aws`](#aws-testcontainers-floci-aws)                     | Testcontainers module for starting a Floci (AWS) container           |
| [`testcontainers-floci-az`](#azure-testcontainers-floci-az)                     | Testcontainers module for starting a Floci Azure container           |
| [`testcontainers-floci-gcp`](#gcp-testcontainers-floci-gcp)                     | Testcontainers module for starting a Floci GCP container             |
| [`testcontainers-floci-oci`](#oci-testcontainers-floci-oci)                     | Testcontainers module for starting a Floci OCI container             |
| `testcontainers-floci-core`                                                     | Shared base classes of the modules above (not used directly)         |
| [`testcontainers-floci-bom`](#bom)                                              | Bill of materials with the versions of all modules above             |
| [`testcontainers-floci`](#aws-testcontainers-floci-aws) (relocated)             | Former name of `testcontainers-floci-aws`, relocated until 3.0.0     |
| [`spring-boot-testcontainers-floci`](#spring-boot-integration) (decommissioned) | Superseded by Spring Cloud AWS's own testcontainers module           |

### The Floci emulators

testcontainers-floci is the Java member of the [Floci](https://github.com/floci-io) Testcontainers family. Floci is
named after [floccus](https://en.wikipedia.org/wiki/Cirrocumulus_floccus), the cloud formation that looks like popcorn.

| Emulator                                           | Cloud | Port |                           Supported                            |
|----------------------------------------------------|-------|:----:|:--------------------------------------------------------------:|
| [floci](https://github.com/floci-io/floci)         | AWS   | 4566 | ✅ [`testcontainers-floci-aws`](#aws-testcontainers-floci-aws) |
| [floci-az](https://github.com/floci-io/floci-az)   | Azure | 4577 | ✅ [`testcontainers-floci-az`](#azure-testcontainers-floci-az) |
| [floci-gcp](https://github.com/floci-io/floci-gcp) | GCP   | 4588 | ✅ [`testcontainers-floci-gcp`](#gcp-testcontainers-floci-gcp) |
| [floci-oci](https://github.com/floci-io/floci-oci) | OCI   | 4599 | ✅ [`testcontainers-floci-oci`](#oci-testcontainers-floci-oci) |

## Installation

### Version compatibility

| testcontainers-floci | Spring Boot integration                                                         | Testcontainers | Release badges                                                                                                                                                                       |
|----------------------|---------------------------------------------------------------------------------|----------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **2.x**              | via [`spring-cloud-aws-testcontainers`](#spring-boot-integration) (4.1.0+)      | 2.x            | [![Maven Central](https://img.shields.io/maven-central/v/io.floci/testcontainers-floci-aws)](https://central.sonatype.com/artifact/io.floci/testcontainers-floci-aws)                |
| **1.x**              | `spring-boot-testcontainers-floci` (Spring Boot 3.5.x / Spring Cloud AWS 3.4.x) | 1.x            | [![Maven Central](https://img.shields.io/maven-central/v/io.floci/testcontainers-floci?filter=1.*)](https://img.shields.io/maven-central/v/io.floci/testcontainers-floci?filter=1.*) |

### BOM

`testcontainers-floci-bom` manages the versions of all modules, so several clouds stay on the same release:

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>io.floci</groupId>
            <artifactId>testcontainers-floci-bom</artifactId>
            <version>${testcontainers-floci.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

```kotlin
testImplementation(platform("io.floci:testcontainers-floci-bom:${testcontainersFlociVersion}"))
testImplementation("io.floci:testcontainers-floci-aws")
```

### AWS: testcontainers-floci-aws

**Maven:**

```xml
<dependency>
    <groupId>io.floci</groupId>
    <artifactId>testcontainers-floci-aws</artifactId>
    <version>${testcontainers-floci.version}</version>
    <scope>test</scope>
</dependency>
```

**Gradle (Kotlin DSL):**

```kotlin
testImplementation("io.floci:testcontainers-floci-aws:${testcontainersFlociVersion}")
```

**Gradle (Groovy DSL):**

```groovy
testImplementation "io.floci:testcontainers-floci-aws:${testcontainersFlociVersion}"
```

Up to 2.16.x this module was published as `io.floci:testcontainers-floci`. Those coordinates keep resolving to
`testcontainers-floci-aws` of the same version through a Maven relocation for all 2.x releases (removed in 3.0.0);
the Java package `io.floci.testcontainers` is unchanged.

### Azure: testcontainers-floci-az

```xml
<dependency>
    <groupId>io.floci</groupId>
    <artifactId>testcontainers-floci-az</artifactId>
    <version>${testcontainers-floci.version}</version>
    <scope>test</scope>
</dependency>
```

### GCP: testcontainers-floci-gcp

```xml
<dependency>
    <groupId>io.floci</groupId>
    <artifactId>testcontainers-floci-gcp</artifactId>
    <version>${testcontainers-floci.version}</version>
    <scope>test</scope>
</dependency>
```

### OCI: testcontainers-floci-oci

```xml
<dependency>
    <groupId>io.floci</groupId>
    <artifactId>testcontainers-floci-oci</artifactId>
    <version>${testcontainers-floci.version}</version>
    <scope>test</scope>
</dependency>
```

Floci OCI never verifies request signatures, so `getConfigProfile()` hands out an OCI configuration profile signed with
a throwaway key generated per container, ready for the SDK's file-based authentication:

```java
try (FlociOciContainer floci = new FlociOciContainer()) {
    floci.start();
    OciConfigProfile profile = floci.getConfigProfile();
    ObjectStorageClient client = ObjectStorageClient.builder()
            .endpoint(floci.getEndpoint())
            .build(new ConfigFileAuthenticationDetailsProvider(profile.writeConfigFile().toString(), profile.getName()));
}
```

### Spring Boot integration

> **`spring-boot-testcontainers-floci` has been decommissioned on `main` and is no longer published for
> `testcontainers-floci` 2.x.** The same `@ServiceConnection` integration between `FlociContainer` and Spring Cloud AWS
> is now provided directly by the [Spring Cloud AWS](https://awspring.io/) project itself, via its own
> `spring-cloud-aws-testcontainers` module, starting from **Spring Cloud AWS 4.1.0**. Depend on that module instead:
>
> ```xml
> <dependency>
>     <groupId>io.awspring.cloud</groupId>
>     <artifactId>spring-cloud-aws-testcontainers</artifactId>
>     <version>4.1.0</version>
>     <scope>test</scope>
> </dependency>
> ```
>
> It is still used together with `testcontainers-floci` (for `FlociContainer` itself) — only the Spring Boot glue
> code moves to Spring Cloud AWS. See
> the [Spring Cloud AWS documentation](https://docs.awspring.io/spring-cloud-aws/docs/current/reference/html/index.html)
> for usage details.
>
> The `1.x` line (Spring Boot 3.x / Spring Cloud AWS 3.4.x) still ships `spring-boot-testcontainers-floci` on the
> `releases/1.x` branch and is unaffected by this change.

## Quick start

### AWS (Java)

```java
import io.floci.testcontainers.FlociContainer;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
class S3IntegrationTest {

    @Container
    static FlociContainer floci = new FlociContainer();

    @Test
    void shouldCreateBucket() {
        S3Client s3 = S3Client.builder()
                .endpointOverride(URI.create(floci.getEndpoint()))
                .region(Region.of(floci.getRegion()))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(floci.getAccessKey(), floci.getSecretKey())))
                .forcePathStyle(true)
                .build();

        s3.createBucket(b -> b.bucket("my-bucket"));

        var buckets = s3.listBuckets().buckets();
        assertThat(buckets).anyMatch(b -> b.name().equals("my-bucket"));
    }
}
```

### AWS (Kotlin)

```kotlin
import io.floci.testcontainers.FlociContainer
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import java.net.URI

@Testcontainers
class S3IntegrationTest {

    companion object {
        @Container
        @JvmStatic
        val floci = FlociContainer()
    }

    @Test
    fun `should create bucket`() {
        val s3 = S3Client.builder()
            .endpointOverride(URI.create(floci.getEndpoint()))
            .region(Region.of(floci.getRegion()))
            .credentialsProvider(
                StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(floci.accessKey, floci.secretKey)
                )
            )
            .forcePathStyle(true)
            .build()

        s3.createBucket { it.bucket("my-bucket") }

        val buckets = s3.listBuckets().buckets()
        assertThat(buckets).anyMatch { it.name() == "my-bucket" }
    }
}
```

### Azure

```java
@Testcontainers
class BlobStorageTest {

    @Container
    static FlociAzContainer floci = new FlociAzContainer();

    @Test
    void shouldUploadBlob() {
        BlobServiceClient blobs = new BlobServiceClientBuilder()
                .connectionString(floci.getStorageConnectionString())
                .buildClient();

        BlobClient blob = blobs.createBlobContainer("my-container").getBlobClient("hello.txt");
        blob.upload(BinaryData.fromString("hello"));

        assertThat(blob.downloadContent().toString()).isEqualTo("hello");
    }
}
```

Storage data planes live under account-prefixed paths of the default account `devstoreaccount1`
(`getBlobEndpoint()`, `getQueueEndpoint()`, `getTableEndpoint()`); ARM management calls go to
`getEndpoint() + "/subscriptions/" + getSubscriptionId() + ...`.

### GCP

```java
@Testcontainers
class StorageTest {

    @Container
    static FlociGcpContainer floci = new FlociGcpContainer();

    @Test
    void shouldUploadObject() {
        Storage storage = StorageOptions.newBuilder()
                .setHost(floci.getEndpoint())
                .setProjectId(floci.getProjectId())
                .setCredentials(NoCredentials.getInstance())
                .build()
                .getService();

        String bucket = storage.create(BucketInfo.of("my-bucket")).getName();
        storage.create(BlobInfo.newBuilder(bucket, "hello.txt").build(), "hello".getBytes(UTF_8));

        assertThat(storage.readAllBytes(bucket, "hello.txt")).asString(UTF_8).isEqualTo("hello");
    }
}
```

REST-based clients such as Cloud Storage or BigQuery take `getEndpoint()` as host.

### OCI

OCI SDK clients sign every request. Floci OCI parses the signature for tenancy and user context but never verifies it,
so an authentication provider with any locally generated RSA key works:

```java
@Testcontainers
class ObjectStorageTest {

    @Container
    static FlociOciContainer floci = new FlociOciContainer();

    @Test
    void shouldCreateBucket() throws Exception {
        ObjectStorageClient objectStorage = ObjectStorageClient.builder()
                .endpoint(floci.getEndpoint())
                .build(authProvider(floci));

        objectStorage.createBucket(CreateBucketRequest.builder()
                .namespaceName(floci.getNamespace())
                .createBucketDetails(CreateBucketDetails.builder()
                        .name("my-bucket")
                        .compartmentId(floci.getTenancyId())
                        .build())
                .build());
    }

    static SimpleAuthenticationDetailsProvider authProvider(FlociOciContainer floci) throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        String privateKeyPem = "-----BEGIN PRIVATE KEY-----\n"
                + Base64.getMimeEncoder().encodeToString(generator.generateKeyPair().getPrivate().getEncoded())
                + "\n-----END PRIVATE KEY-----\n";

        return SimpleAuthenticationDetailsProvider.builder()
                .tenantId(floci.getTenancyId())
                .userId("ocid1.user.oc1..test")
                .fingerprint("aa:bb:cc:dd:ee:ff:00:11:22:33:44:55:66:77:88:99")
                .privateKeySupplier(() -> new ByteArrayInputStream(privateKeyPem.getBytes(StandardCharsets.UTF_8)))
                .region(Region.fromRegionId(floci.getRegion()))
                .build();
    }
}
```

## Service configuration

### AWS

| Method                                | Description                                                                                                    |
|---------------------------------------|----------------------------------------------------------------------------------------------------------------|
| `FlociContainer()`                    | Creates a container with the default image (`floci/floci:latest`)                                              |
| `FlociContainer(String)`              | Creates a container with a custom image tag                                                                    |
| `withRegion(String)`                  | Sets the AWS region (default: `us-east-1`)                                                                     |
| `withDefaultAvailabilityZone(String)` | Sets the default availability zone (default: `us-east-1a`)                                                     |
| `withDefaultAccountId(String)`        | Sets the default AWS account ID (default: `000000000000`)                                                      |
| `withLogLevel(Level)`                 | Sets the Floci log level (`TRACE`, `DEBUG`, `INFO`, `WARN`, `ERROR`)                                           |
| `withAiMockConfigFile(String)`        | Points the fixed-stub AI services (Textract, Comprehend, Rekognition, Translate) at a container mock file      |
| `withAiMockConfig(String)`            | Same, but takes the mock-response file content and copies it into the container for you                        |
| `withDedicatedNetwork()`              | Creates a dedicated Docker network shared by Floci and its sibling containers (RDS, Lambda, ElastiCache, etc.) |
| `withDockerSocket(boolean)`           | Overrides whether the host Docker socket is mounted, bypassing auto-detection (see below)                      |
| `withTlsConfig(...)`                  | Configures TLS/HTTPS (self-signed by default; optionally provide cert/key paths)                               |
| `withStorageConfig(...)`              | Configures persistent storage and volume behaviour                                                             |
| `withSecurityConfig(...)`             | Configures security settings (CORS, private JWT issuer targets, network exposure)                              |
| `withProtocolsConfig(...)`            | Configures RPC wire-protocol handling (e.g. strict protocol claiming)                                          |
| `withAuthConfig(...)`                 | Configures authentication settings (e.g. SigV4 signature validation, presign secret)                           |
| `withInitHooksConfig(...)`            | Configures lifecycle init hook execution (shell, timeouts)                                                     |
| `withPartitionsConfig(...)`           | Configures the served AWS partition and partition/region strictness                                            |
| `withNetworkConfig(...)`              | Configures network settings (e.g. security-group enforcement for EC2/ECS containers)                           |
| `with*Config(...)`                    | Configures service-specific settings                                                                           |

Each AWS service emulated by Floci can be individually configured via a `with*Config(...)` method on
`FlociContainer`. Every service configuration supports at least an `enabled(boolean)` flag to enable or
disable the service. Some services expose additional settings. See the
[Floci documentation](https://floci.io/floci/services/) for the full list of supported services.

Example — disable a service and customize another:

```java
FlociContainer floci = new FlociContainer()
        .withSqsConfig(c -> c.defaultVisibilityTimeout(60).maxMessageSize(131072))
        .withDynamoDbConfig(c -> c.enabled(false));
```

#### Docker socket

Some services (RDS, Lambda, ElastiCache, ECS, and others) spin up sibling Docker containers and need
access to the host Docker socket. `FlociContainer` mounts the socket automatically, but only when at
least one currently enabled service actually needs it — e.g. a container that only uses S3/SQS/DynamoDB
never gets the socket mounted once the Docker-backed services are disabled (all services are enabled by default).

While the socket is mounted, it is bound without an SELinux relabel and the container is started with SELinux label
separation disabled (the equivalent of `--security-opt label=disable`), as the Floci documentation recommends for
SELinux hosts. Without it, a confined container may not connect to the socket on SELinux hosts such as Podman machines,
and every sibling container fails with `Permission denied`. On hosts without SELinux the option has no effect. A
`label=…` security option you set yourself via `withCreateContainerCmdModifier(...)` is left as is.

Use `withDockerSocket(boolean)` to override this auto-detection entirely, regardless of which services
are enabled:

```java
// Never mount the socket, e.g. on hosts where mounting it doesn't work
// and no Docker-backed service is needed
FlociContainer floci = new FlociContainer().withDockerSocket(false);

// Always mount the socket, even if no currently enabled service is detected as needing it
FlociContainer floci = new FlociContainer().withDockerSocket(true);
```

### Azure

| Method                      | Description                                                                                     |
|-----------------------------|-------------------------------------------------------------------------------------------------|
| `FlociAzContainer()`        | Creates a container with the default image (`floci/floci-az:latest`)                            |
| `FlociAzContainer(String)`  | Creates a container with a custom image tag                                                     |
| `withLogLevel(Level)`       | Sets the Floci Azure log level (`TRACE`, `DEBUG`, `INFO`, `WARN`, `ERROR`)                      |
| `withDedicatedNetwork()`    | Creates a dedicated Docker network shared by Floci Azure and the containers it spawns           |
| `withDockerSocket(boolean)` | Overrides whether the host Docker socket is mounted, bypassing auto-detection                   |
| `withTlsConfig(...)`        | Configures TLS/HTTPS (self-signed by default; optionally provide cert/key paths)                |
| `withAuthConfig(...)`       | Configures authentication, e.g. keys of additional storage accounts used to validate SAS tokens |
| `withDirectoryConfig(...)`  | Configures the default cloud and additional tenants/subscriptions of the ARM directory          |
| `withParityConfig(...)`     | Configures how closely Floci Azure follows Azure (`compat`/`azure`/`strict` level and overrides) |
| `with*Config(...)`          | Configures service-specific settings, e.g. `withServiceBusConfig(c -> c.mocked(false))`         |

Docker-backed services (Functions, AKS, Container Registry, Redis, Event Hubs, Service Bus, SQL Database,
PostgreSQL, MySQL, MariaDB, Cosmos DB API engines, Container Instances, Virtual Machines, Container Apps, AI Search)
mount the host Docker socket automatically while they are enabled and not `mocked` (for AI Search: while its Solr
`engineEnabled` is on), exactly like the AWS module. Their sidecar
containers publish their ports directly on the Docker host; the port ranges they use default to 10 ports each (e.g.
`withAksConfig(c -> c.apiServerPortRange(6443, 10))`).

#### HTTPS

Several Azure SDKs (Key Vault, App Configuration, Communication Services, Cosmos DB) only talk HTTPS. Enable TLS and
let the client trust the certificate Floci Azure serves; HTTP and HTTPS share the same port:

```java
FlociAzContainer floci = new FlociAzContainer().withTlsConfig(c -> c.enabled(true));
floci.start();

String certificatePem = floci.getTlsCertificate();      // add it to the trust store of your HTTP client
SecretClient secrets = new SecretClientBuilder()
        .vaultUrl(floci.getHttpsEndpoint() + "/devstoreaccount1-keyvault")
        // ...
        .buildClient();
```

> **Note:** Floci Azure generates some URLs (e.g. the polling URL of long-running Email operations) from its own base
> URL `http://localhost:4577`, which does not match the randomly mapped host port of the container. Clients following
> such URLs need to rewrite them to `getEndpoint()`/`getHttpsEndpoint()`.

### GCP

| Method                      | Description                                                                         |
|-----------------------------|-------------------------------------------------------------------------------------|
| `FlociGcpContainer()`       | Creates a container with the default image (`floci/floci-gcp:latest`)               |
| `FlociGcpContainer(String)` | Creates a container with a custom image tag                                         |
| `withProjectId(String)`     | Sets the default project id                                                         |
| `withLogLevel(Level)`       | Sets the Floci GCP log level (`TRACE`, `DEBUG`, `INFO`, `WARN`, `ERROR`)            |
| `withDedicatedNetwork()`    | Creates a dedicated Docker network shared by Floci GCP and the containers it spawns |
| `withDockerSocket(boolean)` | Overrides whether the host Docker socket is mounted, bypassing auto-detection       |
| `withTlsConfig(...)`        | Configures TLS/HTTPS (self-signed by default; optionally provide cert/key paths)    |
| `withLocationsConfig(...)`  | Configures the location catalog, e.g. strict location validation (`c.strict(true)`) |
| `withProjectsConfig(...)`   | Configures the project registry, e.g. strict mode: only known projects exist (`c.strict(true)`) |
| `with*Config(...)`          | Configures service-specific settings, e.g. `withCloudSqlConfig(c -> c.mock(true))`  |

Docker-backed services (Managed Kafka, Cloud SQL, Cloud Run, GKE, the DuckDB query engine of BigQuery and Compute
Engine instances) mount the host Docker socket automatically while they are enabled and not `mock`ed, exactly like
the other modules. Compute Engine is `mock`ed by default: with `withComputeConfig(c -> c.mock(false))` every instance
runs as a Docker container, and `c.imageCatalog(...)` maps boot images to Docker images of your choice. Their
sidecar containers publish their ports directly on the Docker host (e.g. the IP address and port of a Cloud SQL
instance are reachable from the test); the GKE API server port range defaults to 10 ports
(`withGkeConfig(c -> c.apiServerPortRange(6550, 10))`). Cloud Run services are invoked through the main port, addressed
by the `Host` header of the service URL.

gRPC-based clients (Pub/Sub, Secret Manager, KMS, Logging, ...) connect to `getEmulatorHost()` (`host:port`) via a
plaintext channel; the same value can be used for `PUBSUB_EMULATOR_HOST`-style settings:

```java
TopicAdminClient topics = TopicAdminClient.create(TopicAdminSettings.newBuilder()
        .setTransportChannelProvider(InstantiatingGrpcChannelProvider.newBuilder()
                .setEndpoint(floci.getEmulatorHost())
                .setChannelConfigurator(ManagedChannelBuilder::usePlaintext)
                .build())
        .setCredentialsProvider(NoCredentialsProvider.create())
        .build());
topics.createTopic(TopicName.of(floci.getProjectId(), "my-topic"));
```

#### HTTPS

Enable TLS for clients that insist on HTTPS and let them trust the certificate Floci GCP serves; HTTP and HTTPS share
the same port:

```java
FlociGcpContainer floci = new FlociGcpContainer().withTlsConfig(c -> c.enabled(true));
floci.start();

String certificatePem = floci.getTlsCertificate();      // add it to the trust store of your HTTP or gRPC client
String endpoint = floci.getHttpsEndpoint();
```

### OCI

| Method                      | Description                                                                                         |
|-----------------------------|-----------------------------------------------------------------------------------------------------|
| `FlociOciContainer()`       | Creates a container with the default image (`floci/floci-oci:latest`)                               |
| `FlociOciContainer(String)` | Creates a container with a custom image tag                                                         |
| `withRegion(String)`        | Sets the default region (`FLOCI_OCI_DEFAULT_REGION`)                                                |
| `withRealm(String)`         | Sets the realm used in minted OCIDs (`FLOCI_OCI_DEFAULT_REALM`)                                     |
| `withTenancyId(String)`     | Sets the tenancy used for unsigned requests (`FLOCI_OCI_DEFAULT_TENANCY_ID`)                        |
| `withNamespace(String)`     | Sets the Object Storage namespace (`FLOCI_OCI_DEFAULT_NAMESPACE`)                                   |
| `withLogLevel(Level)`       | Sets the Floci OCI log level (`TRACE`, `DEBUG`, `INFO`, `WARN`, `ERROR`)                            |
| `withDedicatedNetwork()`    | Creates a dedicated Docker network shared by Floci OCI and the containers it spawns                 |
| `withDockerSocket(boolean)` | Overrides whether the host Docker socket is mounted, bypassing auto-detection                       |
| `withTlsConfig(...)`        | Configures TLS/HTTPS (self-signed by default; optionally provide cert/key paths)                    |
| `withAuthConfig(...)`       | Configures authentication, i.e. whether requests have to be signed and how signatures are verified  |
| `with*Config(...)`          | Configures service-specific settings, e.g. `withFunctionsConfig(c -> c.mock(true))`                 |

The services below start sibling containers, so the host Docker socket is mounted automatically while one of them
is enabled and not `mock`. The sidecar containers publish their ports directly on the Docker host; the port ranges
default to 10 ports each:

| Service                   | Sidecar containers                                       | Port range                                                |
|---------------------------|----------------------------------------------------------|-----------------------------------------------------------|
| Streaming                 | one Redpanda broker per stream pool                      | `withStreamingConfig(c -> c.kafkaPortRange(19092, 10))`   |
| Functions                 | Fn server                                                | `withFunctionsConfig(c -> c.serverPortRange(8085, 10))`   |
| OKE                       | one k3s server per cluster                               | `withOkeConfig(c -> c.apiServerPortRange(6443, 10))`      |
| Database with PostgreSQL  | one PostgreSQL server per DB system                      | `withPsqlConfig(c -> c.portRange(15432, 10))`             |
| MySQL HeatWave            | one MySQL server per DB system                           | `withMysqlConfig(c -> c.portRange(13306, 10))`            |
| Autonomous Database       | one ADB Free container per database¹                     | `withDatabaseConfig(c -> c.portRange(11522, 10))`         |
| OCI Cache                 | one Valkey or Redis server per cluster                   | `withRedisConfig(c -> c.portRange(6379, 10))`             |
| Container Registry (OCIR) | one shared registry (`registry:2`)                       | `withArtifactsConfig(c -> c.registryPortRange(5200, 10))` |
| Container Instances       | one pause container plus the containers of each instance | —                                                         |

To connect to a database from the test, start Floci OCI with `withEnv("FLOCI_OCI_DOCKER_ENDPOINT_MODE", "published")`,
so endpoints and `GetConnectionDetails` return the published host port instead of the database container's name.

¹ The Autonomous Database Free image has about 12 GB and each database needs about 4 GB of memory; most tests are
better off with `withDatabaseConfig(c -> c.mock(true))`.

Floci OCI reaches the Fn server by its container name, so real (non-mocked) function invocations need
`withDedicatedNetwork()` and a function image built with a current Fn FDK.

> **Note:** The endpoints Floci OCI returns in responses (e.g. a queue's or stream's `messagesEndpoint`, a vault's
> `managementEndpoint`/`cryptoEndpoint`, the Functions invoke endpoint) are its own base URL `http://localhost:4599`,
> which does not match the randomly mapped host port of the container. Point those clients at `getEndpoint()` instead.

#### HTTPS

Enable TLS to serve HTTPS (HTTP keeps working on the same port). `getEndpoint()` then returns an `https://` URL, and
clients have to trust the self-signed certificate, which `getTlsCertificate()` returns:

```java
FlociOciContainer floci = new FlociOciContainer().withTlsConfig(c -> c.enabled(true));
floci.start();

String certificatePem = floci.getTlsCertificate();      // add it to the trust store of your HTTP client
```

#### Authentication

By default Floci OCI accepts unsigned requests. `withAuthConfig(c -> c.requireSignature(true))` rejects requests
without a structurally valid OCI signature with `401`. The signature itself is only verified with
`signatureVerification(KNOWN_KEYS)` (uploaded API keys and security tokens must verify, unknown keys pass) or
`signatureVerification(STRICT)` (unknown keys are rejected too). In strict mode, trust the key of `getConfigProfile()`
up front:

```java
FlociOciContainer floci = new FlociOciContainer();
OciConfigProfile profile = floci.getConfigProfile();
floci.withCopyFileToContainer(MountableFile.forHostPath(profile.getKeyFile(), 0644), "/keys/test.pem")
        .withAuthConfig(c -> c
                .requireSignature(true)
                .signatureVerification(AuthConfig.SignatureVerification.STRICT)
                .trustedPublicKeys(List.of("/keys/test.pem")));
```


## Container options

### AWS

| Method                         | Description                                                       | Default        |
|--------------------------------|-------------------------------------------------------------------|----------------|
| `getEndpoint()`                | HTTP endpoint URL (e.g. `http://localhost:32781`)                 | —              |
| `getRegion()`                  | Configured AWS region                                             | `us-east-1`    |
| `getDefaultAvailabilityZone()` | Configured default availability zone                              | `us-east-1a`   |
| `getDefaultAccountId()`        | Configured default AWS account ID                                 | `000000000000` |
| `getAccessKey()`               | AWS access key                                                    | `test`         |
| `getSecretKey()`               | AWS secret key                                                    | `test`         |
| `getLogLevel()`                | Configured log level                                              | `WARN`         |
| `getDedicatedNetworkName()`    | Name of the dedicated Docker network, or `null` if not configured | `null`         |
| `getTlsConfig()`               | Current TLS configuration                                         | —              |
| `getTlsCertificate()`          | PEM certificate to trust for HTTPS (requires TLS to be enabled)   | —              |
| `getStorageConfig()`           | Current storage configuration                                     | —              |
| `getSecurityConfig()`          | Current security configuration                                    | —              |
| `getProtocolsConfig()`         | Current protocols configuration                                   | —              |
| `getAuthConfig()`              | Current auth configuration                                        | —              |
| `getInitHooksConfig()`         | Current init hooks configuration                                  | —              |
| `getPartitionsConfig()`        | Current partitions configuration                                  | —              |
| `getNetworkConfig()`           | Current network configuration                                     | —              |
| `get*Config()`                 | Current configuration of a service                                | —              |

### Azure

| Method                         | Description                                                   | Default                                |
|--------------------------------|---------------------------------------------------------------|----------------------------------------|
| `getEndpoint()`                | HTTP endpoint URL (e.g. `http://localhost:32781`)             | —                                      |
| `getHttpsEndpoint()`           | HTTPS endpoint URL (requires TLS to be enabled)               | —                                      |
| `getTlsCertificate()`          | PEM certificate served for HTTPS (requires TLS to be enabled) | —                                      |
| `getAccountName()`             | Default storage account                                       | `devstoreaccount1`                     |
| `getAccountKey()`              | Key of the default storage account                            | well-known development storage key     |
| `getBlobEndpoint()`            | Blob Storage endpoint of the default account                  | —                                      |
| `getQueueEndpoint()`           | Queue Storage endpoint of the default account                 | —                                      |
| `getTableEndpoint()`           | Table Storage endpoint of the default account                 | —                                      |
| `getStorageConnectionString()` | Connection string for Blob, Queue and Table Storage           | —                                      |
| `getSubscriptionId()`          | Default subscription id (`withArmConfig(...)`)                | `00000000-0000-0000-0000-000000000001` |
| `getTenantId()`                | Default Microsoft Entra ID tenant id (`withEntraConfig(...)`) | `00000000-0000-0000-0000-000000000002` |
| `getLogLevel()`                | Configured log level                                          | `WARN`                                 |
| `get*Config()`                 | Current configuration of a service or of TLS/auth             | —                                      |

### GCP

| Method                | Description                                                   | Default       |
|-----------------------|---------------------------------------------------------------|---------------|
| `getEndpoint()`       | HTTP endpoint URL (e.g. `http://localhost:32781`)             | —             |
| `getEmulatorHost()`   | `host:port` for gRPC channels and `*_EMULATOR_HOST` settings  | —             |
| `getHttpsEndpoint()`  | HTTPS endpoint URL (requires TLS to be enabled)               | —             |
| `getTlsCertificate()` | PEM certificate served for HTTPS (requires TLS to be enabled) | —             |
| `getProjectId()`      | Default project id                                            | `floci-local` |
| `getLogLevel()`       | Configured log level                                          | `WARN`        |
| `get*Config()`        | Current configuration of a service or of TLS                  | —             |

### OCI

| Method                      | Description                                                                        | Default                                                                        |
|-----------------------------|------------------------------------------------------------------------------------|--------------------------------------------------------------------------------|
| `getEndpoint()`             | Endpoint URL (e.g. `http://localhost:32781`); `https://` while TLS is enabled      | —                                                                              |
| `getTlsCertificate()`       | PEM certificate served for HTTPS (requires TLS to be enabled)                      | —                                                                              |
| `getRegion()`               | Default region                                                                     | `us-ashburn-1`                                                                 |
| `getRealm()`                | Realm used in minted OCIDs                                                         | `oc1`                                                                          |
| `getTenancyId()`            | OCID of the tenancy used for unsigned requests                                     | `ocid1.tenancy.oc1..flocilocaltenancy0000000000000000000000000000000000000000` |
| `getNamespace()`            | Object Storage namespace                                                           | `floci-local`                                                                  |
| `getLogLevel()`             | Configured log level                                                               | `WARN`                                                                         |
| `getDedicatedNetworkName()` | Name of the dedicated Docker network, or `null` if not configured                  | `null`                                                                         |
| `get*Config()`              | Current configuration of a service or of TLS/auth                                  | —                                                                              |

### Control plane

Every container talks to its emulator's control plane under `/_floci`, the same paths on all four clouds:

| Purpose              | Contract path              | Used by                                             | Legacy fallback (images before the contract)                                          |
|----------------------|----------------------------|-----------------------------------------------------|---------------------------------------------------------------------------------------|
| Health / readiness   | `GET /_floci/health`       | the first startup check (all clouds)                      | GCP `/_floci-gcp/health`, OCI `/_floci-oci/health`; AWS and Azure use the same path   |
| Hook-aware readiness | `GET /_floci/init`         | startup then waits for boolean `completed.ready: true` (all clouds) | GCP `/_floci-gcp/init`, OCI `/_floci-oci/init`; older Azure has none (health is used) |
| State reset          | `POST /_floci/state/reset` | `reset()`; any `2xx` counts                         | Azure `/_admin/reset` (`204`), GCP `/_floci-gcp/state/reset`, OCI `/_floci-oci/state/reset` |
| TLS certificate      | `GET /_floci/tls-cert`     | `getTlsCertificate()`                               | AWS `/_floci/ca.pem`, GCP `/_floci-gcp/tls-cert`; OCI none (copied from the container) |

The contract ships in Floci 2.6.0, Floci Azure 0.18.0, Floci GCP 0.14.0 and Floci OCI 0.7.0. Older images keep
working: a `404` on `/_floci/health` marks an image as pre-contract, and the container then uses the legacy paths
until it stops. AWS and Azure images serve `/_floci/health` either way, so for them each path with a different
legacy entry (Azure reset, AWS TLS certificate) decides on its first call: a `404` is retried on the legacy path, which
is kept for the container's life if it answers. `getControlPlane().getMode()` reports what was detected (`CONTRACT`,
`LEGACY` or `UNDETECTED`). A container that finds another cloud's emulator on its port fails with, e.g.,
`port 4566 answered as floci-az, expected floci (aws)`.

## Docker image tags

By default each module runs the floating `latest` tag of its emulator image (`floci/floci:latest`,
`floci/floci-az:latest`), so you always test against the current emulator. Pass an image name to the constructor to
pin a release or follow `main`:

```java
new FlociContainer("floci/floci:x.y.z");          // a specific release
new FlociAzContainer("floci/floci-az:nightly");   // built from main every night
new FlociGcpContainer("floci/floci-gcp:latest");  // last release
```

Every emulator publishes `latest`, `x.y.z` and `nightly` tags.

## Requirements

- Java 17+
- Docker

## Building and testing

```bash
mvn -B test                                    # unit tests of all modules, no Docker needed
mvn -B verify                                  # plus the integration tests, which start real Floci containers
mvn -B verify -pl testcontainers-floci-gcp -am # one cloud, as CI does
```

Integration tests are tagged `integration` and run by Failsafe against the emulator images pinned in
`.github/docker-images.txt`; add `-Dfloci.test-image.tag=nightly` to run them against another tag. That file has two
sets: `[contract]`, which the whole suite runs on, and `[pre-contract]`, which only each module's
`ControlPlaneFallbackTest` runs on to keep the legacy control-plane fallback covered.
See [CONTRIBUTING.md](CONTRIBUTING.md) for the project layout, the branching model, and how to add a service.

## Other languages

| Language             | Repository                                                                             |
|----------------------|----------------------------------------------------------------------------------------|
| Java                 | **testcontainers-floci** (this repo)                                                   |
| Node.js / TypeScript | [testcontainers-floci-node](https://github.com/floci-io/testcontainers-floci-node)     |
| Python               | [testcontainers-floci-python](https://github.com/floci-io/testcontainers-floci-python) |
| Go                   | [testcontainers-floci-go](https://github.com/floci-io/testcontainers-floci-go)         |
| .NET                 | [testcontainers-floci-dotnet](https://github.com/floci-io/testcontainers-floci-dotnet) |

## Community

- 💬 [Slack](https://floci.io/slack): quick questions and
  community chat
- 🗣️ [GitHub Discussions](https://github.com/orgs/floci-io/discussions): ideas, design tradeoffs, and proposals
- [CONTRIBUTING.md](CONTRIBUTING.md) · [SECURITY.md](SECURITY.md) · [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) · [MAINTAINERS.md](MAINTAINERS.md)

## License

MIT. See [LICENSE](LICENSE).

---

<div align="center">

Floci™ is a trademark of Hector Ventura. Code is MIT-licensed; see
[TRADEMARK.md](https://github.com/floci-io/.github/blob/main/TRADEMARK.md) for name and logo use.

</div>
