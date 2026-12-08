package io.floci.testcontainers.oci.services;

import com.oracle.bmc.dns.DnsClient;
import com.oracle.bmc.dns.model.CreateZoneDetails;
import com.oracle.bmc.dns.model.PatchRRSetDetails;
import com.oracle.bmc.dns.model.Record;
import com.oracle.bmc.dns.model.RecordOperation;
import com.oracle.bmc.dns.model.Zone;
import com.oracle.bmc.dns.requests.CreateZoneRequest;
import com.oracle.bmc.dns.requests.GetRRSetRequest;
import com.oracle.bmc.dns.requests.PatchRRSetRequest;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DnsServiceTest extends AbstractServiceTest {

    @Test
    void shouldManageZoneRecords() {
        try (DnsClient dns = client(DnsClient.builder())) {
            String zoneName = "tc-" + System.nanoTime() + ".example";
            Zone zone = dns.createZone(CreateZoneRequest.builder()
                    .createZoneDetails(CreateZoneDetails.builder()
                            .name(zoneName)
                            .compartmentId(tenancyId())
                            .zoneType(CreateZoneDetails.ZoneType.Primary)
                            .build())
                    .build()).getZone();
            assertThat(zone.getLifecycleState()).isEqualTo(Zone.LifecycleState.Active);

            String domain = "www." + zoneName;
            dns.patchRRSet(PatchRRSetRequest.builder()
                    .zoneNameOrId(zone.getId())
                    .domain(domain)
                    .rtype("A")
                    .patchRRSetDetails(PatchRRSetDetails.builder()
                            .items(List.of(RecordOperation.builder()
                                    .operation(RecordOperation.Operation.Add)
                                    .domain(domain)
                                    .rtype("A")
                                    .rdata("192.0.2.10")
                                    .ttl(60)
                                    .build()))
                            .build())
                    .build());

            assertThat(dns.getRRSet(GetRRSetRequest.builder()
                    .zoneNameOrId(zone.getId())
                    .domain(domain)
                    .rtype("A")
                    .build()).getRRSet().getItems())
                    .extracting(Record::getRdata)
                    .containsExactly("192.0.2.10");
        }
    }
}
