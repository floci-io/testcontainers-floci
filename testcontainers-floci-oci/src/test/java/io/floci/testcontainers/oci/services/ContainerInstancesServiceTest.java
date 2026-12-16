package io.floci.testcontainers.oci.services;

import com.oracle.bmc.containerinstances.ContainerInstanceClient;
import com.oracle.bmc.containerinstances.model.ContainerInstance;
import com.oracle.bmc.containerinstances.model.CreateContainerDetails;
import com.oracle.bmc.containerinstances.model.CreateContainerInstanceDetails;
import com.oracle.bmc.containerinstances.model.CreateContainerInstanceShapeConfigDetails;
import com.oracle.bmc.containerinstances.model.CreateContainerVnicDetails;
import com.oracle.bmc.containerinstances.model.OperationStatus;
import com.oracle.bmc.containerinstances.requests.CreateContainerInstanceRequest;
import com.oracle.bmc.containerinstances.requests.DeleteContainerInstanceRequest;
import com.oracle.bmc.containerinstances.requests.GetContainerInstanceRequest;
import com.oracle.bmc.containerinstances.requests.GetWorkRequestRequest;
import com.oracle.bmc.containerinstances.requests.ListContainerInstanceShapesRequest;
import com.oracle.bmc.containerinstances.requests.RetrieveLogsRequest;
import com.oracle.bmc.identity.IdentityClient;
import com.oracle.bmc.identity.requests.ListAvailabilityDomainsRequest;
import io.floci.testcontainers.oci.FlociOciContainer;
import io.floci.testcontainers.oci.TestNetworks;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class ContainerInstancesServiceTest extends AbstractServiceTest {

    // the default registry.k8s.io/pause is not reachable everywhere; the same image from Docker Hub
    private static final String PAUSE_IMAGE = "rancher/mirrored-pause:3.10";

    @Test
    void shouldListShapes() {
        try (ContainerInstanceClient containerInstances = client(ContainerInstanceClient.builder())) {
            assertThat(containerInstances.listContainerInstanceShapes(ListContainerInstanceShapesRequest.builder()
                    .compartmentId(tenancyId())
                    .build()).getContainerInstanceShapeCollection().getItems())
                    .extracting(shape -> shape.getName())
                    .contains("CI.Standard.E4.Flex");
        }
    }

    @Test
    void shouldCreateMockedContainerInstance() {
        try (FlociOciContainer mocked = new FlociOciContainer(IMAGE)
                .withContainerInstancesConfig(c -> c.mock(true))) {
            mocked.start();

            try (ContainerInstanceClient containerInstances = client(mocked, ContainerInstanceClient.builder())) {
                ContainerInstance instance = createContainerInstance(containerInstances, mocked);

                assertThat(instance.getLifecycleState()).isEqualTo(ContainerInstance.LifecycleState.Active);
            }
        }
    }

    @Test
    void shouldRunContainerInstanceInDocker() throws Exception {
        try (FlociOciContainer container = new FlociOciContainer(IMAGE)
                .withContainerInstancesConfig(c -> c.pauseImage(PAUSE_IMAGE))) {
            container.start();

            try (ContainerInstanceClient containerInstances = client(container, ContainerInstanceClient.builder())) {
                ContainerInstance instance = createContainerInstance(containerInstances, container);
                try {
                    assertThat(instance.getLifecycleState()).isEqualTo(ContainerInstance.LifecycleState.Active);

                    String containerId = instance.getContainers().get(0).getContainerId();
                    String logs = await().atMost(Duration.ofSeconds(30)).pollInterval(Duration.ofMillis(500))
                            .until(() -> logs(containerInstances, containerId), log -> log.contains("hello"));
                    assertThat(logs).contains("hello from testcontainers");
                } finally {
                    containerInstances.deleteContainerInstance(DeleteContainerInstanceRequest.builder()
                            .containerInstanceId(instance.getId())
                            .build());
                }
            }
        }
    }

    /**
     * Creation runs in the background: the container instance becomes {@code ACTIVE} and its work request
     * {@code SUCCEEDED} once its containers run (at once in mock mode).
     */
    private static ContainerInstance createContainerInstance(ContainerInstanceClient containerInstances,
                                                             FlociOciContainer container) {
        String availabilityDomain;
        try (IdentityClient identity = client(container, IdentityClient.builder())) {
            availabilityDomain = identity.listAvailabilityDomains(ListAvailabilityDomainsRequest.builder()
                    .compartmentId(container.getTenancyId())
                    .build()).getItems().get(0).getName();
        }
        var created = containerInstances.createContainerInstance(CreateContainerInstanceRequest.builder()
                .createContainerInstanceDetails(CreateContainerInstanceDetails.builder()
                        .compartmentId(container.getTenancyId())
                        .availabilityDomain(availabilityDomain)
                        .displayName("ci-" + System.nanoTime())
                        .shape("CI.Standard.E4.Flex")
                        .shapeConfig(CreateContainerInstanceShapeConfigDetails.builder()
                                .ocpus(1f)
                                .memoryInGBs(2f)
                                .build())
                        .containers(List.of(CreateContainerDetails.builder()
                                .imageUrl("busybox:1.36")
                                .displayName("hello")
                                .command(List.of("sh", "-c"))
                                .arguments(List.of("echo hello from testcontainers; exec sleep 300"))
                                .build()))
                        .vnics(List.of(CreateContainerVnicDetails.builder()
                                .subnetId(TestNetworks.create(container).subnetId())
                                .build()))
                        .build())
                .build());

        await().atMost(Duration.ofMinutes(3)).pollInterval(Duration.ofSeconds(1)).until(() -> containerInstances
                .getWorkRequest(GetWorkRequestRequest.builder().workRequestId(created.getOpcWorkRequestId()).build())
                .getWorkRequest().getStatus(), status -> status != OperationStatus.InProgress
                && status != OperationStatus.Accepted);
        return containerInstances.getContainerInstance(GetContainerInstanceRequest.builder()
                .containerInstanceId(created.getContainerInstance().getId())
                .build()).getContainerInstance();
    }

    private static String logs(ContainerInstanceClient containerInstances, String containerId) throws Exception {
        try (InputStream stream = containerInstances.retrieveLogs(RetrieveLogsRequest.builder()
                .containerId(containerId)
                .build()).getInputStream()) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
