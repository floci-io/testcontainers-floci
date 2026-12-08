package io.floci.testcontainers.oci.services;

import com.oracle.bmc.loadbalancer.LoadBalancerClient;
import com.oracle.bmc.loadbalancer.model.LoadBalancerShape;
import com.oracle.bmc.loadbalancer.requests.ListShapesRequest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoadBalancerServiceTest extends AbstractServiceTest {

    @Test
    void shouldListShapes() {
        try (LoadBalancerClient loadBalancers = client(LoadBalancerClient.builder())) {
            assertThat(loadBalancers.listShapes(ListShapesRequest.builder()
                    .compartmentId(tenancyId())
                    .build()).getItems())
                    .extracting(LoadBalancerShape::getName)
                    .isNotEmpty();
        }
    }
}
