package io.floci.testcontainers.oci.services;

import com.oracle.bmc.monitoring.MonitoringClient;
import com.oracle.bmc.monitoring.model.Alarm;
import com.oracle.bmc.monitoring.model.AlarmStatusSummary;
import com.oracle.bmc.monitoring.model.CreateAlarmDetails;
import com.oracle.bmc.monitoring.model.Datapoint;
import com.oracle.bmc.monitoring.model.MetricData;
import com.oracle.bmc.monitoring.model.MetricDataDetails;
import com.oracle.bmc.monitoring.model.PostMetricDataDetails;
import com.oracle.bmc.monitoring.model.SummarizeMetricsDataDetails;
import com.oracle.bmc.monitoring.requests.CreateAlarmRequest;
import com.oracle.bmc.monitoring.requests.ListAlarmsStatusRequest;
import com.oracle.bmc.monitoring.requests.PostMetricDataRequest;
import com.oracle.bmc.monitoring.requests.SummarizeMetricsDataRequest;
import com.oracle.bmc.ons.NotificationControlPlaneClient;
import com.oracle.bmc.ons.model.CreateTopicDetails;
import com.oracle.bmc.ons.requests.CreateTopicRequest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class MonitoringServiceTest extends AbstractServiceTest {

    private static MonitoringClient monitoring;

    @BeforeAll
    static void createClient() {
        monitoring = client(MonitoringClient.builder());
    }

    @AfterAll
    static void closeClient() {
        monitoring.close();
    }

    @Test
    void shouldPostAndSummarizeMetricData() {
        String namespace = "tc_" + System.nanoTime();
        var posted = monitoring.postMetricData(PostMetricDataRequest.builder()
                .postMetricDataDetails(PostMetricDataDetails.builder()
                        .metricData(List.of(MetricDataDetails.builder()
                                .namespace(namespace)
                                .compartmentId(tenancyId())
                                .name("orders")
                                .dimensions(Map.of("country", "NL"))
                                .datapoints(List.of(
                                        Datapoint.builder().timestamp(minutesAgo(3)).value(5.0).build(),
                                        Datapoint.builder().timestamp(minutesAgo(2)).value(10.0).build()))
                                .build()))
                        .build())
                .build()).getPostMetricDataResponseDetails();
        assertThat(posted.getFailedMetricsCount()).isZero();

        List<MetricData> data = monitoring.summarizeMetricsData(SummarizeMetricsDataRequest.builder()
                .compartmentId(tenancyId())
                .summarizeMetricsDataDetails(SummarizeMetricsDataDetails.builder()
                        .namespace(namespace)
                        .query("orders[1h].sum()")
                        .build())
                .build()).getItems();

        assertThat(data).hasSize(1);
        assertThat(data.get(0).getDimensions()).containsEntry("country", "NL");
        assertThat(data.get(0).getAggregatedDatapoints())
                .last()
                .satisfies(datapoint -> assertThat(datapoint.getValue()).isEqualTo(15.0));
    }

    @Test
    void shouldCreateAlarm() {
        String topicId;
        try (NotificationControlPlaneClient notifications = client(NotificationControlPlaneClient.builder())) {
            topicId = notifications.createTopic(CreateTopicRequest.builder()
                    .createTopicDetails(CreateTopicDetails.builder()
                            .name("alarms-" + System.nanoTime())
                            .compartmentId(tenancyId())
                            .build())
                    .build()).getNotificationTopic().getTopicId();
        }

        Alarm alarm = monitoring.createAlarm(CreateAlarmRequest.builder()
                .createAlarmDetails(CreateAlarmDetails.builder()
                        .displayName("errors")
                        .compartmentId(tenancyId())
                        .metricCompartmentId(tenancyId())
                        .namespace("tc_alarms")
                        .query("errors[1m].count() > 10")
                        .severity(Alarm.Severity.Error)
                        .destinations(List.of(topicId))
                        .isEnabled(true)
                        .build())
                .build()).getAlarm();

        assertThat(alarm.getLifecycleState()).isEqualTo(Alarm.LifecycleState.Active);
        assertThat(monitoring.listAlarmsStatus(ListAlarmsStatusRequest.builder()
                .compartmentId(tenancyId())
                .build()).getItems())
                .filteredOn(status -> status.getId().equals(alarm.getId()))
                .extracting(AlarmStatusSummary::getStatus)
                .containsExactly(AlarmStatusSummary.Status.Ok);
    }

    private static Date minutesAgo(int minutes) {
        return Date.from(Instant.now().truncatedTo(ChronoUnit.MINUTES).minus(minutes, ChronoUnit.MINUTES)
                .plusSeconds(10));
    }
}
