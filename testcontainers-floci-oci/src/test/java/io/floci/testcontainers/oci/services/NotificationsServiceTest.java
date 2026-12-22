package io.floci.testcontainers.oci.services;

import com.oracle.bmc.ons.NotificationControlPlaneClient;
import com.oracle.bmc.ons.NotificationDataPlaneClient;
import com.oracle.bmc.ons.model.CreateSubscriptionDetails;
import com.oracle.bmc.ons.model.CreateTopicDetails;
import com.oracle.bmc.ons.model.MessageDetails;
import com.oracle.bmc.ons.model.NotificationTopic;
import com.oracle.bmc.ons.model.Subscription;
import com.oracle.bmc.ons.requests.CreateSubscriptionRequest;
import com.oracle.bmc.ons.requests.CreateTopicRequest;
import com.oracle.bmc.ons.requests.GetConfirmSubscriptionRequest;
import com.oracle.bmc.ons.requests.GetSubscriptionRequest;
import com.oracle.bmc.ons.requests.PublishMessageRequest;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class NotificationsServiceTest extends AbstractServiceTest {

    private static final Pattern CONFIRMATION_URL = Pattern.compile("\"confirmationUrl\":\"([^\"]+)\"");

    @Test
    void shouldConfirmSubscriptionAndPublishMessage() throws Exception {
        try (NotificationControlPlaneClient controlPlane = client(NotificationControlPlaneClient.builder());
             NotificationDataPlaneClient dataPlane = client(NotificationDataPlaneClient.builder())) {
            NotificationTopic topic = controlPlane.createTopic(CreateTopicRequest.builder()
                    .createTopicDetails(CreateTopicDetails.builder()
                            .name("topic-" + System.nanoTime())
                            .compartmentId(tenancyId())
                            .build())
                    .build()).getNotificationTopic();
            assertThat(topic.getLifecycleState()).isEqualTo(NotificationTopic.LifecycleState.Active);

            Subscription subscription = dataPlane.createSubscription(CreateSubscriptionRequest.builder()
                    .createSubscriptionDetails(CreateSubscriptionDetails.builder()
                            .topicId(topic.getTopicId())
                            .compartmentId(tenancyId())
                            .protocol("EMAIL")
                            .endpoint("test@example.com")
                            .build())
                    .build()).getSubscription();
            assertThat(subscription.getLifecycleState()).isEqualTo(Subscription.LifecycleState.Pending);

            // Floci OCI keeps the confirmation an EMAIL subscription would have received
            Map<String, String> confirmation = query(capturedConfirmationUrl(subscription.getId()));
            dataPlane.getConfirmSubscription(GetConfirmSubscriptionRequest.builder()
                    .id(subscription.getId())
                    .token(confirmation.get("token"))
                    .protocol(confirmation.get("protocol"))
                    .build());
            assertThat(dataPlane.getSubscription(GetSubscriptionRequest.builder()
                    .subscriptionId(subscription.getId())
                    .build()).getSubscription().getLifecycleState()).isEqualTo(Subscription.LifecycleState.Active);

            String messageId = dataPlane.publishMessage(PublishMessageRequest.builder()
                    .topicId(topic.getTopicId())
                    .messageDetails(MessageDetails.builder().title("Alert").body("disk full").build())
                    .build()).getPublishResult().getMessageId();
            assertThat(messageId).isNotBlank();
            await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                    assertThat(capturedMessages(subscription.getId())).contains(messageId, "disk full"));
        }
    }

    private static String capturedMessages(String subscriptionId) throws Exception {
        HttpResponse<String> response = HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create(
                        floci.getEndpoint() + "/_floci-oci/notifications/messages?subscriptionId=" + subscriptionId))
                .build(), HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(200);
        return response.body();
    }

    private static String capturedConfirmationUrl(String subscriptionId) throws Exception {
        String messages = capturedMessages(subscriptionId);
        Matcher matcher = CONFIRMATION_URL.matcher(messages);
        assertThat(matcher.find()).as(messages).isTrue();
        return matcher.group(1);
    }

    private static Map<String, String> query(String url) {
        Map<String, String> params = new HashMap<>();
        for (String pair : URI.create(url).getRawQuery().split("&")) {
            String[] keyValue = pair.split("=", 2);
            params.put(keyValue[0], URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8));
        }
        return params;
    }
}
