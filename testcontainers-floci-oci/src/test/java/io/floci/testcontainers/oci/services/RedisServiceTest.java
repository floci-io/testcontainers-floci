package io.floci.testcontainers.oci.services;

import com.oracle.bmc.redis.RedisClusterClient;
import com.oracle.bmc.redis.model.CreateRedisClusterDetails;
import com.oracle.bmc.redis.model.OperationStatus;
import com.oracle.bmc.redis.model.RedisCluster;
import com.oracle.bmc.redis.requests.CreateRedisClusterRequest;
import com.oracle.bmc.redis.requests.DeleteRedisClusterRequest;
import com.oracle.bmc.redis.requests.GetRedisClusterRequest;
import com.oracle.bmc.redis.requests.GetWorkRequestRequest;
import io.floci.testcontainers.oci.FlociOciContainer;
import io.floci.testcontainers.oci.TestNetworking;
import io.floci.testcontainers.oci.TestTls;
import org.junit.jupiter.api.Test;

import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class RedisServiceTest extends AbstractServiceTest {

    private static final int CLUSTER_PORT = 16379;

    @Test
    void shouldCreateMockedCluster() {
        try (FlociOciContainer mocked = new FlociOciContainer(IMAGE)
                .withRedisConfig(c -> c.mock(true))) {
            mocked.start();

            try (RedisClusterClient clusters = client(mocked, RedisClusterClient.builder())) {
                RedisCluster cluster = createCluster(clusters, mocked);

                assertThat(cluster.getLifecycleState()).isEqualTo(RedisCluster.LifecycleState.Active);
            }
        }
    }

    @Test
    void shouldRunClusterInValkeyContainer() throws Exception {
        // a single host port, so the cluster's published port is known
        try (FlociOciContainer container = new FlociOciContainer(IMAGE)
                .withRedisConfig(c -> c.portRange(CLUSTER_PORT, 1))) {
            container.start();

            try (RedisClusterClient clusters = client(container, RedisClusterClient.builder())) {
                RedisCluster cluster = createCluster(clusters, container);
                try {
                    assertThat(cluster.getLifecycleState()).isEqualTo(RedisCluster.LifecycleState.Active);
                    // the Valkey container is published by Floci OCI on the Docker host
                    assertThat(ping(container, cluster)).isEqualTo("+PONG");
                } finally {
                    clusters.deleteRedisCluster(DeleteRedisClusterRequest.builder()
                            .redisClusterId(cluster.getId())
                            .build());
                }
            }
        }
    }

    /**
     * Creation runs in the background: the cluster becomes {@code ACTIVE} and its work request {@code SUCCEEDED}
     * once it answers {@code PING} (at once in mock mode).
     */
    private static RedisCluster createCluster(RedisClusterClient clusters, FlociOciContainer container) {
        var created = clusters.createRedisCluster(CreateRedisClusterRequest.builder()
                .createRedisClusterDetails(CreateRedisClusterDetails.builder()
                        .compartmentId(container.getTenancyId())
                        .displayName("cache-" + System.nanoTime())
                        .nodeCount(1)
                        .nodeMemoryInGBs(2.0f)
                        .softwareVersion(RedisCluster.SoftwareVersion.Valkey81)
                        .subnetId(TestNetworking.createSubnet(container))
                        .build())
                .build());

        await().atMost(Duration.ofMinutes(3)).pollInterval(Duration.ofSeconds(1)).until(() -> clusters
                .getWorkRequest(GetWorkRequestRequest.builder().workRequestId(created.getOpcWorkRequestId()).build())
                .getWorkRequest().getStatus(), status -> status != OperationStatus.InProgress
                && status != OperationStatus.Accepted);
        return clusters.getRedisCluster(GetRedisClusterRequest.builder()
                .redisClusterId(created.getRedisCluster().getId())
                .build()).getRedisCluster();
    }

    /** Sends RESP PING over TLS, verifying the sidecar CA and the SDK-returned server name. */
    private static String ping(FlociOciContainer container, RedisCluster cluster) throws Exception {
        HttpResponse<String> ca = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build().send(
                HttpRequest.newBuilder(URI.create(container.getEndpoint() + "/_floci/sidecar-ca"))
                        .timeout(Duration.ofSeconds(5)).build(), HttpResponse.BodyHandlers.ofString());
        assertThat(ca.statusCode()).isEqualTo(200);
        assertThat(cluster.getPrimaryFqdn()).isNotBlank();
        try (Socket plain = new Socket()) {
            plain.connect(new InetSocketAddress(container.getHost(), CLUSTER_PORT), 5000);
            try (SSLSocket socket = (SSLSocket) TestTls.sslContextTrusting(ca.body()).getSocketFactory()
                    .createSocket(plain, cluster.getPrimaryFqdn(), CLUSTER_PORT, true)) {
                SSLParameters parameters = socket.getSSLParameters();
                parameters.setEndpointIdentificationAlgorithm("HTTPS");
                socket.setSSLParameters(parameters);
                socket.setSoTimeout(5000);
                socket.startHandshake();
                OutputStream out = socket.getOutputStream();
                out.write("PING\r\n".getBytes(StandardCharsets.UTF_8));
                out.flush();
                return new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))
                        .readLine();
            }
        }
    }
}
