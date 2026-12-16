package io.floci.testcontainers.oci.services;

import com.oracle.bmc.events.EventsClient;
import com.oracle.bmc.events.model.ActionDetailsList;
import com.oracle.bmc.events.model.CreateRuleDetails;
import com.oracle.bmc.events.model.CreateStreamingServiceActionDetails;
import com.oracle.bmc.events.model.Rule;
import com.oracle.bmc.events.requests.CreateRuleRequest;
import com.oracle.bmc.objectstorage.ObjectStorageClient;
import com.oracle.bmc.objectstorage.model.CreateBucketDetails;
import com.oracle.bmc.objectstorage.requests.CreateBucketRequest;
import com.oracle.bmc.streaming.StreamAdminClient;
import com.oracle.bmc.streaming.StreamClient;
import com.oracle.bmc.streaming.model.CreateCursorDetails;
import com.oracle.bmc.streaming.model.CreateStreamDetails;
import com.oracle.bmc.streaming.model.Message;
import com.oracle.bmc.streaming.requests.CreateCursorRequest;
import com.oracle.bmc.streaming.requests.CreateStreamRequest;
import com.oracle.bmc.streaming.requests.GetMessagesRequest;
import io.floci.testcontainers.oci.FlociOciContainer;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class EventsServiceTest extends AbstractServiceTest {

    @Test
    void shouldDeliverObjectStorageEventToStream() {
        // a mocked Streaming keeps the stream's messages in Floci OCI itself, without a Redpanda broker
        try (FlociOciContainer container = new FlociOciContainer(IMAGE)
                .withStreamingConfig(c -> c.mock(true))) {
            container.start();
            String compartmentId = container.getTenancyId();
            String bucket = "events-" + System.nanoTime();

            try (StreamAdminClient admin = client(container, StreamAdminClient.builder());
                 StreamClient data = client(container, StreamClient.builder());
                 EventsClient events = client(container, EventsClient.builder());
                 ObjectStorageClient objectStorage = client(container, ObjectStorageClient.builder())) {
                String streamId = admin.createStream(CreateStreamRequest.builder()
                        .createStreamDetails(CreateStreamDetails.builder()
                                .name("events-" + System.nanoTime())
                                .partitions(1)
                                .compartmentId(compartmentId)
                                .build())
                        .build()).getStream().getId();

                Rule rule = events.createRule(CreateRuleRequest.builder()
                        .createRuleDetails(CreateRuleDetails.builder()
                                .compartmentId(compartmentId)
                                .displayName("bucket-created")
                                .isEnabled(true)
                                .condition("{\"eventType\": \"com.oraclecloud.objectstorage.createbucket\"}")
                                .actions(ActionDetailsList.builder()
                                        .actions(List.of(CreateStreamingServiceActionDetails.builder()
                                                .isEnabled(true)
                                                .streamId(streamId)
                                                .build()))
                                        .build())
                                .build())
                        .build()).getRule();
                assertThat(rule.getLifecycleState()).isEqualTo(Rule.LifecycleState.Active);

                objectStorage.createBucket(CreateBucketRequest.builder()
                        .namespaceName(container.getNamespace())
                        .createBucketDetails(CreateBucketDetails.builder()
                                .name(bucket)
                                .compartmentId(compartmentId)
                                .build())
                        .build());

                // delivery runs in the background
                String cursor = data.createCursor(CreateCursorRequest.builder()
                        .streamId(streamId)
                        .createCursorDetails(CreateCursorDetails.builder()
                                .partition("0")
                                .type(CreateCursorDetails.Type.TrimHorizon)
                                .build())
                        .build()).getCursor().getValue();
                List<Message> messages = await().atMost(Duration.ofSeconds(30))
                        .until(() -> data.getMessages(GetMessagesRequest.builder()
                                .streamId(streamId)
                                .cursor(cursor)
                                .limit(10)
                                .build()).getItems(), items -> !items.isEmpty());

                assertThat(new String(messages.get(0).getValue(), StandardCharsets.UTF_8))
                        .contains("com.oraclecloud.objectstorage.createbucket")
                        .contains(bucket);
            }
        }
    }
}
