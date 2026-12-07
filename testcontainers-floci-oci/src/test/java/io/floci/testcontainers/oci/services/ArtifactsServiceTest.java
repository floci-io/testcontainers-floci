package io.floci.testcontainers.oci.services;

import com.oracle.bmc.artifacts.ArtifactsClient;
import com.oracle.bmc.artifacts.model.ContainerRepository;
import com.oracle.bmc.artifacts.model.ContainerRepositorySummary;
import com.oracle.bmc.artifacts.model.CreateContainerRepositoryDetails;
import com.oracle.bmc.artifacts.model.UpdateContainerConfigurationDetails;
import com.oracle.bmc.artifacts.requests.CreateContainerRepositoryRequest;
import com.oracle.bmc.artifacts.requests.GetContainerConfigurationRequest;
import com.oracle.bmc.artifacts.requests.ListContainerImagesRequest;
import com.oracle.bmc.artifacts.requests.ListContainerRepositoriesRequest;
import com.oracle.bmc.artifacts.requests.UpdateContainerConfigurationRequest;
import io.floci.testcontainers.oci.FlociOciContainer;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ArtifactsServiceTest extends AbstractServiceTest {

    @Test
    void shouldManageContainerRepositories() {
        try (ArtifactsClient artifacts = client(ArtifactsClient.builder())) {
            String name = "tc/app-" + System.nanoTime();
            ContainerRepository repository = artifacts.createContainerRepository(
                    CreateContainerRepositoryRequest.builder()
                            .createContainerRepositoryDetails(CreateContainerRepositoryDetails.builder()
                                    .compartmentId(tenancyId())
                                    .displayName(name)
                                    .isPublic(false)
                                    .build())
                            .build()).getContainerRepository();

            assertThat(repository.getLifecycleState()).isEqualTo(ContainerRepository.LifecycleState.Available);
            assertThat(artifacts.listContainerRepositories(ListContainerRepositoriesRequest.builder()
                    .compartmentId(tenancyId())
                    .displayName(name)
                    .build()).getContainerRepositoryCollection().getItems())
                    .extracting(ContainerRepositorySummary::getId)
                    .containsExactly(repository.getId());
        }
    }

    @Test
    void shouldUpdateContainerConfigurationWhenMocked() {
        // without a registry container, the management plane works fully and image lists are empty
        try (FlociOciContainer mocked = new FlociOciContainer(IMAGE)
                .disableAllServices()
                .withArtifactsConfig(c -> c.enabled(true).mock(true))) {
            mocked.start();

            try (ArtifactsClient artifacts = client(mocked, ArtifactsClient.builder())) {
                artifacts.updateContainerConfiguration(UpdateContainerConfigurationRequest.builder()
                        .compartmentId(mocked.getTenancyId())
                        .updateContainerConfigurationDetails(UpdateContainerConfigurationDetails.builder()
                                .isRepositoryCreatedOnFirstPush(true)
                                .build())
                        .build());

                assertThat(artifacts.getContainerConfiguration(GetContainerConfigurationRequest.builder()
                        .compartmentId(mocked.getTenancyId())
                        .build()).getContainerConfiguration().getIsRepositoryCreatedOnFirstPush()).isTrue();
                assertThat(artifacts.listContainerImages(ListContainerImagesRequest.builder()
                        .compartmentId(mocked.getTenancyId())
                        .build()).getContainerImageCollection().getItems()).isEmpty();
            }
        }
    }
}
