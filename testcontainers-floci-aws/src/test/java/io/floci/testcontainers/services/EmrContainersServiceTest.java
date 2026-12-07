package io.floci.testcontainers.services;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import software.amazon.awssdk.services.emrcontainers.EmrContainersClient;
import software.amazon.awssdk.services.emrcontainers.model.ContainerProviderType;
import software.amazon.awssdk.services.emrcontainers.model.FailureReason;
import software.amazon.awssdk.services.emrcontainers.model.JobRun;
import software.amazon.awssdk.services.emrcontainers.model.JobRunState;
import software.amazon.awssdk.services.emrcontainers.model.VirtualCluster;
import software.amazon.awssdk.services.emrcontainers.model.VirtualClusterState;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@TestMethodOrder(OrderAnnotation.class)
class EmrContainersServiceTest extends AbstractServiceTest {

    private static final String ROLE = "arn:aws:iam::000000000000:role/emr-job";

    // No EKS cluster of this name exists, so a job run fails the way AWS documents it.
    private static final String EKS_CLUSTER = "no-such-eks-cluster";

    static EmrContainersClient emrContainers;

    static String virtualClusterId;

    @BeforeAll
    static void setUp() {
        emrContainers = client(EmrContainersClient.builder());
    }

    @Test
    @Order(1)
    void shouldCreateVirtualCluster() {
        var response = emrContainers.createVirtualCluster(b -> b
                .name("test-virtual-cluster-" + System.currentTimeMillis())
                .clientToken(UUID.randomUUID().toString())
                .containerProvider(p -> p.type(ContainerProviderType.EKS).id(EKS_CLUSTER)
                        .info(i -> i.eksInfo(e -> e.namespace("spark")))));

        assertThat(response.id()).isNotBlank();
        virtualClusterId = response.id();
    }

    @Test
    @Order(2)
    void shouldDescribeVirtualCluster() {
        var cluster = emrContainers.describeVirtualCluster(b -> b.id(virtualClusterId)).virtualCluster();

        assertThat(cluster.state()).isEqualTo(VirtualClusterState.RUNNING);
        assertThat(cluster.containerProvider().info().eksInfo().namespace()).isEqualTo("spark");
        assertThat(emrContainers.listVirtualClusters(b -> b.states(VirtualClusterState.RUNNING)).virtualClusters())
                .extracting(VirtualCluster::id)
                .contains(virtualClusterId);
    }

    @Test
    @Order(3)
    void shouldFailJobRunOnMissingEksCluster() {
        String runId = emrContainers.startJobRun(b -> b
                .virtualClusterId(virtualClusterId)
                .name("pi")
                .clientToken(UUID.randomUUID().toString())
                .executionRoleArn(ROLE)
                .releaseLabel("emr-7.5.0-latest")
                .jobDriver(d -> d.sparkSubmitJobDriver(s -> s.entryPoint("s3://bucket/pi.py")))).id();

        JobRun run = emrContainers.describeJobRun(b -> b.virtualClusterId(virtualClusterId).id(runId)).jobRun();

        assertThat(run.state()).isEqualTo(JobRunState.FAILED);
        assertThat(run.failureReason()).isEqualTo(FailureReason.CLUSTER_UNAVAILABLE);
        assertThat(emrContainers.listJobRuns(b -> b.virtualClusterId(virtualClusterId)).jobRuns())
                .extracting(JobRun::id)
                .contains(runId);
    }

    @Test
    @Order(4)
    void shouldDeleteVirtualCluster() {
        emrContainers.deleteVirtualCluster(b -> b.id(virtualClusterId));

        assertThat(emrContainers.listVirtualClusters(b -> b.states(VirtualClusterState.RUNNING)).virtualClusters())
                .extracting(VirtualCluster::id)
                .doesNotContain(virtualClusterId);
    }
}
