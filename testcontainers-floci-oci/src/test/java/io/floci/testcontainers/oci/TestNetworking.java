package io.floci.testcontainers.oci;

import com.oracle.bmc.core.VirtualNetworkClient;
import com.oracle.bmc.core.model.CreateSubnetDetails;
import com.oracle.bmc.core.model.CreateVcnDetails;
import com.oracle.bmc.core.requests.CreateSubnetRequest;
import com.oracle.bmc.core.requests.CreateVcnRequest;

/** Network prerequisites owned by the test container's in-memory state. */
public final class TestNetworking {
    private TestNetworking() {
    }

    public static String createVcn(FlociOciContainer container) {
        try (VirtualNetworkClient network = client(container)) {
            return network.createVcn(CreateVcnRequest.builder()
                    .createVcnDetails(CreateVcnDetails.builder()
                            .compartmentId(container.getTenancyId())
                            .displayName("test-vcn")
                            .cidrBlock("10.0.0.0/16")
                            .build())
                    .build()).getVcn().getId();
        }
    }

    public static String createSubnet(FlociOciContainer container) {
        String vcnId = createVcn(container);
        try (VirtualNetworkClient network = client(container)) {
            return network.createSubnet(CreateSubnetRequest.builder()
                    .createSubnetDetails(CreateSubnetDetails.builder()
                            .compartmentId(container.getTenancyId())
                            .vcnId(vcnId)
                            .displayName("test-subnet")
                            .cidrBlock("10.0.1.0/24")
                            .build())
                    .build()).getSubnet().getId();
        }
    }

    private static VirtualNetworkClient client(FlociOciContainer container) {
        return VirtualNetworkClient.builder().endpoint(container.getEndpoint())
                .build(TestAuthenticationProviders.forContainer(container));
    }
}
