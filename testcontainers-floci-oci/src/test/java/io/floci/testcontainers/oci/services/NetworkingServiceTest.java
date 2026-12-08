package io.floci.testcontainers.oci.services;

import com.oracle.bmc.core.VirtualNetworkClient;
import com.oracle.bmc.core.model.CreateSubnetDetails;
import com.oracle.bmc.core.model.CreateVcnDetails;
import com.oracle.bmc.core.model.Subnet;
import com.oracle.bmc.core.model.Vcn;
import com.oracle.bmc.core.requests.CreateSubnetRequest;
import com.oracle.bmc.core.requests.CreateVcnRequest;
import com.oracle.bmc.core.requests.DeleteVcnRequest;
import com.oracle.bmc.core.requests.ListSubnetsRequest;
import com.oracle.bmc.model.BmcException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NetworkingServiceTest extends AbstractServiceTest {

    @Test
    void shouldCreateVcnAndSubnet() {
        try (VirtualNetworkClient network = client(VirtualNetworkClient.builder())) {
            Vcn vcn = network.createVcn(CreateVcnRequest.builder()
                    .createVcnDetails(CreateVcnDetails.builder()
                            .compartmentId(tenancyId())
                            .displayName("vcn-" + System.nanoTime())
                            .cidrBlocks(List.of("10.0.0.0/16"))
                            .build())
                    .build()).getVcn();
            // a VCN comes with its default route table, security list and DHCP options
            assertThat(vcn.getLifecycleState()).isEqualTo(Vcn.LifecycleState.Available);
            assertThat(vcn.getDefaultRouteTableId()).isNotBlank();
            assertThat(vcn.getDefaultSecurityListId()).isNotBlank();

            Subnet subnet = network.createSubnet(CreateSubnetRequest.builder()
                    .createSubnetDetails(CreateSubnetDetails.builder()
                            .compartmentId(tenancyId())
                            .vcnId(vcn.getId())
                            .displayName("subnet")
                            .cidrBlock("10.0.1.0/24")
                            .build())
                    .build()).getSubnet();

            assertThat(network.listSubnets(ListSubnetsRequest.builder()
                    .compartmentId(tenancyId())
                    .vcnId(vcn.getId())
                    .build()).getItems()).extracting(Subnet::getId).containsExactly(subnet.getId());
            // a VCN that still has subnets cannot be deleted
            assertThatThrownBy(() -> network.deleteVcn(DeleteVcnRequest.builder().vcnId(vcn.getId()).build()))
                    .isInstanceOfSatisfying(BmcException.class, e -> assertThat(e.getStatusCode()).isEqualTo(409));
        }
    }
}
