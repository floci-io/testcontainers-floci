package io.floci.testcontainers.core.testing;

import com.github.dockerjava.api.command.InspectImageResponse;
import com.github.dockerjava.api.exception.NotFoundException;
import com.github.dockerjava.api.model.Container;
import io.floci.testcontainers.core.AbstractFlociContainer;
import org.testcontainers.DockerClientFactory;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;

/** Inspects emulator-created children independently of their network membership. */
public final class NetworkCompatibility {
    private NetworkCompatibility() {
    }

    public static Set<String> containerIds() {
        Set<String> ids = new HashSet<>();
        for (Container container : DockerClientFactory.instance().client().listContainersCmd().withShowAll(true).exec()) {
            ids.add(container.getId());
        }
        return ids;
    }

    public static void assertNewChildrenUseNetwork(Set<String> before, AbstractFlociContainer<?> emulator, Predicate<String> image) {
        String network = emulator.getDedicatedNetworkName();
        List<Container> created = DockerClientFactory.instance().client().listContainersCmd().withShowAll(true).exec()
                .stream().filter(container -> !before.contains(container.getId())).toList();
        List<Container> children = created.stream().filter(container -> matchesImage(container, image)).toList();
        assertThat(children).as("new emulator-created child containers; observed images: %s; emulator logs:\n%s",
                created.stream().map(Container::getImage).toList(), emulator.getLogs()).isNotEmpty();
        for (Container child : children) {
            assertThat(DockerClientFactory.instance().client().inspectContainerCmd(child.getId()).exec()
                    .getNetworkSettings().getNetworks())
                    .as("networks of child %s (%s)", child.getId(), child.getImage()).containsKey(network);
        }
    }
    private static boolean matchesImage(Container child, Predicate<String> image) {
        if (image.test(child.getImage())) {
            return true;
        }
        // Legacy engines can create by immutable image ID; recover its repository names locally.
        try {
            InspectImageResponse inspected = DockerClientFactory.instance().client().inspectImageCmd(child.getImage()).exec();
            if (inspected.getRepoTags() != null) {
                for (String tag : inspected.getRepoTags()) {
                    if (image.test(tag)) {
                        return true;
                    }
                }
            }
            return false;
        } catch (NotFoundException disappeared) {
            return false;
        }
    }

}
