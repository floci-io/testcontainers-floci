package io.floci.testcontainers.oci.services;

import com.oracle.bmc.nosql.NosqlClient;
import com.oracle.bmc.nosql.model.CreateTableDetails;
import com.oracle.bmc.nosql.model.QueryDetails;
import com.oracle.bmc.nosql.model.TableLimits;
import com.oracle.bmc.nosql.model.UpdateRowDetails;
import com.oracle.bmc.nosql.model.WorkRequest;
import com.oracle.bmc.nosql.requests.CreateTableRequest;
import com.oracle.bmc.nosql.requests.GetRowRequest;
import com.oracle.bmc.nosql.requests.GetWorkRequestRequest;
import com.oracle.bmc.nosql.requests.QueryRequest;
import com.oracle.bmc.nosql.requests.UpdateRowRequest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class NosqlServiceTest extends AbstractServiceTest {

    @Test
    void shouldStoreAndQueryRows() {
        try (NosqlClient nosql = client(NosqlClient.builder())) {
            String table = "users_" + System.nanoTime();
            var created = nosql.createTable(CreateTableRequest.builder()
                    .createTableDetails(CreateTableDetails.builder()
                            .name(table)
                            .compartmentId(tenancyId())
                            .ddlStatement("CREATE TABLE " + table
                                    + " (id INTEGER, name STRING, info JSON, PRIMARY KEY (id))")
                            .tableLimits(TableLimits.builder()
                                    .maxReadUnits(10)
                                    .maxWriteUnits(10)
                                    .maxStorageInGBs(1)
                                    .build())
                            .build())
                    .build());
            WorkRequest workRequest = nosql.getWorkRequest(GetWorkRequestRequest.builder()
                    .workRequestId(created.getOpcWorkRequestId())
                    .build()).getWorkRequest();
            assertThat(workRequest.getStatus()).isEqualTo(WorkRequest.Status.Succeeded);

            for (int i = 1; i <= 3; i++) {
                nosql.updateRow(UpdateRowRequest.builder()
                        .tableNameOrId(table)
                        .updateRowDetails(UpdateRowDetails.builder()
                                .compartmentId(tenancyId())
                                .value(Map.of("id", i, "name", "user" + i, "info", Map.of("tier", i)))
                                .build())
                        .build());
            }

            assertThat(nosql.getRow(GetRowRequest.builder()
                    .tableNameOrId(table)
                    .compartmentId(tenancyId())
                    .key(List.of("id:2"))
                    .build()).getRow().getValue()).containsEntry("name", "user2");
            assertThat(nosql.query(QueryRequest.builder()
                    .queryDetails(QueryDetails.builder()
                            .compartmentId(tenancyId())
                            .statement("SELECT id, name FROM " + table + " t WHERE t.info.tier >= 2 ORDER BY id DESC")
                            .build())
                    .build()).getQueryResultCollection().getItems())
                    .extracting(item -> item.get("name"))
                    .containsExactly("user3", "user2");
        }
    }
}
