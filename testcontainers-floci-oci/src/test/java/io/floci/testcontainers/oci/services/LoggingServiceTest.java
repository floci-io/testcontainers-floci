package io.floci.testcontainers.oci.services;

import com.oracle.bmc.logging.LoggingManagementClient;
import com.oracle.bmc.logging.model.CreateLogDetails;
import com.oracle.bmc.logging.model.CreateLogGroupDetails;
import com.oracle.bmc.logging.model.OperationStatus;
import com.oracle.bmc.logging.model.WorkRequest;
import com.oracle.bmc.logging.requests.CreateLogGroupRequest;
import com.oracle.bmc.logging.requests.CreateLogRequest;
import com.oracle.bmc.logging.requests.GetWorkRequestRequest;
import com.oracle.bmc.loggingingestion.LoggingClient;
import com.oracle.bmc.loggingingestion.model.LogEntry;
import com.oracle.bmc.loggingingestion.model.LogEntryBatch;
import com.oracle.bmc.loggingingestion.model.PutLogsDetails;
import com.oracle.bmc.loggingingestion.requests.PutLogsRequest;
import com.oracle.bmc.loggingsearch.LogSearchClient;
import com.oracle.bmc.loggingsearch.model.SearchLogsDetails;
import com.oracle.bmc.loggingsearch.model.SearchResponse;
import com.oracle.bmc.loggingsearch.requests.SearchLogsRequest;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class LoggingServiceTest extends AbstractServiceTest {

    @Test
    void shouldPutAndSearchLogEntries() {
        try (LoggingManagementClient management = client(LoggingManagementClient.builder());
             LoggingClient ingestion = client(LoggingClient.builder());
             LogSearchClient search = client(LogSearchClient.builder())) {
            String groupName = "logs-" + System.nanoTime();
            String groupId = identifier(management, management.createLogGroup(CreateLogGroupRequest.builder()
                    .createLogGroupDetails(CreateLogGroupDetails.builder()
                            .compartmentId(tenancyId())
                            .displayName(groupName)
                            .build())
                    .build()).getOpcWorkRequestId());
            String logId = identifier(management, management.createLog(CreateLogRequest.builder()
                    .logGroupId(groupId)
                    .createLogDetails(CreateLogDetails.builder()
                            .displayName("api")
                            .logType(CreateLogDetails.LogType.Custom)
                            .build())
                    .build()).getOpcWorkRequestId());

            ingestion.putLogs(PutLogsRequest.builder()
                    .logId(logId)
                    .putLogsDetails(PutLogsDetails.builder()
                            .specversion("1.0")
                            .logEntryBatches(List.of(LogEntryBatch.builder()
                                    .source("testcontainers")
                                    .type("com.example.api")
                                    .defaultlogentrytime(Date.from(Instant.now().minusSeconds(5)))
                                    .entries(List.of(
                                            LogEntry.builder().id("1").data("{\"level\":\"ERROR\",\"code\":7}").build(),
                                            LogEntry.builder().id("2").data("{\"level\":\"INFO\",\"code\":0}").build()))
                                    .build()))
                            .build())
                    .build());

            SearchResponse response = search.searchLogs(SearchLogsRequest.builder()
                    .searchLogsDetails(SearchLogsDetails.builder()
                            .timeStart(Date.from(Instant.now().minus(1, ChronoUnit.HOURS)))
                            .timeEnd(Date.from(Instant.now().plus(1, ChronoUnit.MINUTES)))
                            .searchQuery("search \"" + tenancyId() + "/" + groupName + "/api\""
                                    + " | where data.level = 'ERROR'")
                            .build())
                    .build()).getSearchResponse();

            assertThat(response.getSummary().getResultCount()).isEqualTo(1);
            Map<?, ?> content = (Map<?, ?>) ((Map<?, ?>) response.getResults().get(0).getData()).get("logContent");
            assertThat(((Map<?, ?>) content.get("data")).get("code")).isEqualTo(7);
            assertThat(content.get("source")).isEqualTo("testcontainers");
        }
    }

    /**
     * Mutations answer a work request; the new OCID is its resource's identifier.
     */
    private static String identifier(LoggingManagementClient management, String workRequestId) {
        WorkRequest workRequest = management.getWorkRequest(GetWorkRequestRequest.builder()
                .workRequestId(workRequestId)
                .build()).getWorkRequest();
        assertThat(workRequest.getStatus()).isEqualTo(OperationStatus.Succeeded);
        return workRequest.getResources().get(0).getIdentifier();
    }
}
