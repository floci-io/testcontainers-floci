package io.floci.testcontainers.services;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.testcontainers.images.RemoteDockerImage;
import org.testcontainers.utility.DockerImageName;
import software.amazon.awssdk.http.apache5.Apache5HttpClient;
import software.amazon.awssdk.services.mwaa.MwaaClient;
import software.amazon.awssdk.services.mwaa.model.EnvironmentStatus;
import software.amazon.awssdk.services.s3.S3Client;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@TestMethodOrder(OrderAnnotation.class)
class MwaaServiceTest extends AbstractServiceTest {

    static MwaaClient mwaa;

    private static final String SOURCE_BUCKET = "mwaa-bucket";
    private static final String ENVIRONMENT_NAME = "test-environment-" + System.currentTimeMillis();
    // Image Floci runs for the default Airflow version (apache/airflow:<version>-<pythonTag>)
    private static final String AIRFLOW_IMAGE = "apache/airflow:2.10.5-python3.11";

    @BeforeAll
    static void setUp() {
        // CreateEnvironment synchronously pulls the Postgres and Airflow (~2 GB) images and starts both
        // containers. On a cold image cache that outlasts the SDK's default ~30s socket read timeout, and
        // the SDK's retry of the still-running create collides with it on the container names, which
        // leaves the environment CREATE_FAILED. Pull the images up front (Testcontainers aborts and
        // retries stalled pulls) and extend the timeout so a slow create is never retried.
        new RemoteDockerImage(DockerImageName.parse(floci.getMwaaConfig().getDefaultPostgresImage())).get();
        new RemoteDockerImage(DockerImageName.parse(AIRFLOW_IMAGE)).get();

        mwaa = client(MwaaClient.builder()
                .httpClientBuilder(Apache5HttpClient.builder().socketTimeout(Duration.ofMinutes(5))));

        // Real (non-mock) mode doesn't validate the bucket up front, but it does poll
        // DagS3Path from it once the environment is up - create the bucket for realism.
        S3Client s3 = client(S3Client.builder().forcePathStyle(true));
        s3.createBucket(b -> b.bucket(SOURCE_BUCKET));
    }

    @Test
    @Order(1)
    void shouldCreateEnvironment() {
        var response = mwaa.createEnvironment(b -> b
                .name(ENVIRONMENT_NAME)
                .executionRoleArn("arn:aws:iam::000000000000:role/mwaa-role")
                .sourceBucketArn("arn:aws:s3:::" + SOURCE_BUCKET)
                .dagS3Path("dags")
                // Required, as in AWS: two subnets and at least one security group. Floci accepts IDs
                // EC2 does not know and then keeps the Airflow container off any VPC network.
                .networkConfiguration(n -> n
                        .subnetIds("subnet-mwaa-a", "subnet-mwaa-b")
                        .securityGroupIds("sg-mwaa")));

        assertThat(response.arn()).isNotBlank();
    }

    @Test
    @Order(2)
    void shouldGetEnvironment() {
        // Real mode boots dedicated Postgres + Airflow containers and only reaches AVAILABLE
        // once Airflow's own /health endpoint reports the metadatabase and scheduler healthy,
        // so this happens asynchronously rather than immediately.
        await().atMost(Duration.ofSeconds(300))
                .pollInterval(Duration.ofSeconds(5))
                .untilAsserted(() -> {
                    var response = mwaa.getEnvironment(b -> b.name(ENVIRONMENT_NAME));
                    assertThat(response.environment().status()).isEqualTo(EnvironmentStatus.AVAILABLE);
                });

        var response = mwaa.getEnvironment(b -> b.name(ENVIRONMENT_NAME));
        assertThat(response.environment().name()).isEqualTo(ENVIRONMENT_NAME);
        assertThat(response.environment().airflowVersion()).isEqualTo("2.10.5");
    }

    @Test
    @Order(3)
    void shouldListEnvironmentsContainsCreatedEnvironment() {
        List<String> environments = mwaa.listEnvironments(b -> {}).environments();

        assertThat(environments).contains(ENVIRONMENT_NAME);
    }

    @Test
    @Order(4)
    void shouldUpdateEnvironment() {
        String newRoleArn = "arn:aws:iam::000000000000:role/mwaa-role-updated";

        mwaa.updateEnvironment(b -> b
                .name(ENVIRONMENT_NAME)
                .executionRoleArn(newRoleArn));

        var response = mwaa.getEnvironment(b -> b.name(ENVIRONMENT_NAME));
        assertThat(response.environment().executionRoleArn()).isEqualTo(newRoleArn);
    }

    @Test
    @Order(5)
    void shouldCreateWebLoginToken() {
        var response = mwaa.createWebLoginToken(b -> b.name(ENVIRONMENT_NAME));

        assertThat(response.webToken()).isNotBlank();
        assertThat(response.webServerHostname()).isNotBlank();
    }

    @Test
    @Order(6)
    void shouldCreateCliToken() {
        var response = mwaa.createCliToken(b -> b.name(ENVIRONMENT_NAME));

        assertThat(response.cliToken()).isNotBlank();
        assertThat(response.webServerHostname()).isNotBlank();
    }

    @Test
    @Order(7)
    void shouldDeleteEnvironment() {
        mwaa.deleteEnvironment(b -> b.name(ENVIRONMENT_NAME));

        // As in AWS, the environment can stay listed as DELETING until its containers are removed.
        await().atMost(Duration.ofMinutes(2))
                .pollInterval(Duration.ofSeconds(2))
                .untilAsserted(() -> assertThat(mwaa.listEnvironments(b -> {}).environments())
                        .doesNotContain(ENVIRONMENT_NAME));
    }
}
