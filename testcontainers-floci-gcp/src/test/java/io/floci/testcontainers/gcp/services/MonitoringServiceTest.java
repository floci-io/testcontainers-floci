package io.floci.testcontainers.gcp.services;

import com.google.api.Metric;
import com.google.api.MetricDescriptor;
import com.google.api.MonitoredResource;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.cloud.monitoring.v3.MetricServiceClient;
import com.google.cloud.monitoring.v3.MetricServiceSettings;
import com.google.cloud.monitoring.v3.UptimeCheckServiceClient;
import com.google.cloud.monitoring.v3.UptimeCheckServiceSettings;
import com.google.monitoring.v3.ListTimeSeriesRequest;
import com.google.monitoring.v3.Point;
import com.google.monitoring.v3.ProjectName;
import com.google.monitoring.v3.TimeInterval;
import com.google.monitoring.v3.TimeSeries;
import com.google.monitoring.v3.TypedValue;
import com.google.monitoring.v3.UptimeCheckConfig;
import com.google.protobuf.Duration;
import com.google.protobuf.Timestamp;
import io.floci.testcontainers.gcp.FlociGcpContainer;
import io.grpc.ManagedChannelBuilder;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static java.time.Duration.ofSeconds;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class MonitoringServiceTest extends AbstractServiceTest {

    @Test
    void shouldWriteAndListTimeSeries() throws Exception {
        String metricType = "custom.googleapis.com/" + uniqueName("metric");
        Instant now = Instant.now();

        try (MetricServiceClient client = MetricServiceClient.create(MetricServiceSettings.newBuilder()
                .setTransportChannelProvider(grpcChannelProvider())
                .setCredentialsProvider(noCredentials())
                .build())) {
            client.createTimeSeries(ProjectName.of(projectId()), List.of(TimeSeries.newBuilder()
                    .setMetric(Metric.newBuilder().setType(metricType))
                    .setResource(MonitoredResource.newBuilder().setType("global"))
                    .setMetricKind(MetricDescriptor.MetricKind.GAUGE)
                    .setValueType(MetricDescriptor.ValueType.DOUBLE)
                    .addPoints(Point.newBuilder()
                            .setInterval(TimeInterval.newBuilder().setEndTime(timestamp(now)))
                            .setValue(TypedValue.newBuilder().setDoubleValue(42.0)))
                    .build()));

            List<TimeSeries> timeSeries = listTimeSeries(client, projectId(), "metric.type = \"" + metricType + "\"");

            assertThat(timeSeries).singleElement()
                    .satisfies(series -> assertThat(series.getPoints(0).getValue().getDoubleValue()).isEqualTo(42.0));
        }
    }

    @Test
    void shouldProbeUptimeCheck() throws Exception {
        // A short prober tick, so the new check is probed within about a second instead of up to ten
        try (FlociGcpContainer probingFloci = new FlociGcpContainer(IMAGE)
                .withMonitoringConfig(c -> c.uptimeTickIntervalSeconds(1))) {
            probingFloci.start();
            String project = probingFloci.getProjectId();
            InstantiatingGrpcChannelProvider channelProvider = InstantiatingGrpcChannelProvider.newBuilder()
                    .setEndpoint(probingFloci.getEmulatorHost())
                    .setChannelConfigurator(ManagedChannelBuilder::usePlaintext)
                    .build();

            try (UptimeCheckServiceClient uptimeChecks = UptimeCheckServiceClient.create(
                    UptimeCheckServiceSettings.newBuilder()
                            .setTransportChannelProvider(channelProvider)
                            .setCredentialsProvider(noCredentials())
                            .build());
                 MetricServiceClient metrics = MetricServiceClient.create(MetricServiceSettings.newBuilder()
                         .setTransportChannelProvider(channelProvider)
                         .setCredentialsProvider(noCredentials())
                         .build())) {
                // Floci GCP probes its own port from inside the container. A TCP check, because HTTP checks against
                // Floci GCP's own port (gRPC and REST on one port) fail without a response in Floci GCP 0.14.0.
                UptimeCheckConfig check = uptimeChecks.createUptimeCheckConfig("projects/" + project,
                        UptimeCheckConfig.newBuilder()
                                .setDisplayName(uniqueName("self"))
                                .setMonitoredResource(MonitoredResource.newBuilder()
                                        .setType("uptime_url")
                                        .putLabels("project_id", project)
                                        .putLabels("host", "localhost"))
                                .setTcpCheck(UptimeCheckConfig.TcpCheck.newBuilder()
                                        .setPort(FlociGcpContainer.PORT))
                                .setPeriod(Duration.newBuilder().setSeconds(60))
                                .setTimeout(Duration.newBuilder().setSeconds(10))
                                .build());

                await().atMost(ofSeconds(30))
                        .pollInterval(ofSeconds(1))
                        .untilAsserted(() -> assertThat(listTimeSeries(metrics, project,
                                "metric.type = \"monitoring.googleapis.com/uptime_check/check_passed\""))
                                .singleElement()
                                .satisfies(series -> {
                                    assertThat(series.getMetric().getLabelsMap())
                                            .containsEntry("check_id", check.getName()
                                                    .substring(check.getName().lastIndexOf('/') + 1));
                                    assertThat(series.getPoints(0).getValue().getBoolValue()).isTrue();
                                }));
            }
        }
    }

    private static List<TimeSeries> listTimeSeries(MetricServiceClient client, String project, String filter) {
        Instant now = Instant.now();
        List<TimeSeries> timeSeries = new ArrayList<>();
        client.listTimeSeries(ListTimeSeriesRequest.newBuilder()
                        .setName(ProjectName.of(project).toString())
                        .setFilter(filter)
                        .setInterval(TimeInterval.newBuilder()
                                .setStartTime(timestamp(now.minusSeconds(300)))
                                .setEndTime(timestamp(now.plusSeconds(300))))
                        .build())
                .iterateAll().forEach(timeSeries::add);
        return timeSeries;
    }

    private static Timestamp timestamp(Instant instant) {
        return Timestamp.newBuilder().setSeconds(instant.getEpochSecond()).setNanos(instant.getNano()).build();
    }
}
