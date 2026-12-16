package io.floci.testcontainers.oci;

import com.oracle.bmc.core.VirtualNetworkClient;
import com.oracle.bmc.core.model.CreateSubnetDetails;
import com.oracle.bmc.core.model.CreateVcnDetails;
import com.oracle.bmc.core.requests.CreateSubnetRequest;
import com.oracle.bmc.core.requests.CreateVcnRequest;

import java.util.List;

/**
 * Creates a VCN and a subnet in a Floci OCI container, for the resources that reference one (OKE clusters, Functions
 * applications, PostgreSQL DB systems, …): since 0.8.0 Floci OCI rejects network OCIDs that do not exist. The
 * container needs the Networking service enabled. The networks are not deleted; they go away with the container.
 */
public final class TestNetworks {

    /**
     * A VCN and a subnet of it.
     *
     * @param vcnId    the OCID of the VCN
     * @param subnetId the OCID of the subnet
     */
    public record Network(String vcnId, String subnetId) {
    }

    private TestNetworks() {
    }

    /**
     * Creates a VCN ({@code 10.0.0.0/16}) and a subnet ({@code 10.0.0.0/24}) in the tenancy of the given container.
     *
     * @param container the started Floci OCI container
     * @return the created network
     */
    public static Network create(FlociOciContainer container) {
        String compartmentId = container.getTenancyId();
        String name = "net-" + System.nanoTime();
        VirtualNetworkClient.Builder builder = VirtualNetworkClient.builder();
        builder.endpoint(container.getEndpoint());
        try (VirtualNetworkClient network = builder.build(TestAuthenticationProviders.forContainer(container))) {
            String vcnId = network.createVcn(CreateVcnRequest.builder()
                    .createVcnDetails(CreateVcnDetails.builder()
                            .compartmentId(compartmentId)
                            .displayName(name + "-vcn")
                            .cidrBlocks(List.of("10.0.0.0/16"))
                            .build())
                    .build()).getVcn().getId();
            String subnetId = network.createSubnet(CreateSubnetRequest.builder()
                    .createSubnetDetails(CreateSubnetDetails.builder()
                            .compartmentId(compartmentId)
                            .vcnId(vcnId)
                            .displayName(name + "-subnet")
                            .cidrBlock("10.0.0.0/24")
                            .build())
                    .build()).getSubnet().getId();
            return new Network(vcnId, subnetId);
        }
    }
}
