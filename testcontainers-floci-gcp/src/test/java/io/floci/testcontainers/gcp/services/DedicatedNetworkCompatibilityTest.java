package io.floci.testcontainers.gcp.services;

import com.google.api.gax.core.NoCredentialsProvider;
import com.google.cloud.run.v2.Container;
import com.google.cloud.run.v2.ContainerPort;
import com.google.cloud.run.v2.CreateServiceRequest;
import com.google.cloud.run.v2.RevisionTemplate;
import com.google.cloud.run.v2.Service;
import com.google.cloud.run.v2.ServicesClient;
import com.google.cloud.run.v2.ServicesSettings;
import io.floci.testcontainers.core.testing.NetworkCompatibility;
import io.floci.testcontainers.core.testing.TestImages;
import io.floci.testcontainers.gcp.FlociGcpContainer;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Tag("integration")
class DedicatedNetworkCompatibilityTest {
    @Test
    void legacyCloudRunChildJoinsTheDedicatedNetwork() throws Exception {
        try (FlociGcpContainer floci = new FlociGcpContainer(TestImages.preContractImage(FlociGcpContainer.DESCRIPTOR))
                .disableAllServices().withCloudRunConfig(config -> config.enabled(true)).withDedicatedNetwork()) {
            floci.start();
            Set<String> before = NetworkCompatibility.containerIds();
            String id = "network-" + UUID.randomUUID().toString().substring(0, 8);
            try (ServicesClient client = ServicesClient.create(ServicesSettings.newHttpJsonBuilder()
                    .setEndpoint(floci.getEndpoint()).setCredentialsProvider(NoCredentialsProvider.create()).build())) {
                Service service = client.createServiceAsync(CreateServiceRequest.newBuilder()
                        .setParent("projects/floci-local/locations/us-central1").setServiceId(id)
                        .setService(Service.newBuilder().setTemplate(RevisionTemplate.newBuilder()
                                .addContainers(Container.newBuilder().setImage("nginx:alpine")
                                        .addPorts(ContainerPort.newBuilder().setContainerPort(80))))).build())
                        .get(240, TimeUnit.SECONDS);
                try {
                    NetworkCompatibility.assertNewChildrenUseNetwork(before, floci,
                            image -> image.startsWith("nginx:"));
                } finally {
                    client.deleteServiceAsync(service.getName()).get(60, TimeUnit.SECONDS);
                }
            }
        }
    }
}
