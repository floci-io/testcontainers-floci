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
import io.floci.testcontainers.oci.TestNetworks;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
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
                    assertThat(ping(container.getHost(), CLUSTER_PORT)).isEqualTo("+PONG");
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
                        .subnetId(TestNetworks.create(container).subnetId())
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

    /**
     * Sends an inline RESP {@code PING} and returns the first line of the reply.
     */
    private static String ping(String host, int port) throws Exception {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 5000);
            socket.setSoTimeout(5000);
            OutputStream out = socket.getOutputStream();
            out.write("PING\r\n".getBytes(StandardCharsets.UTF_8));
            out.flush();
            return new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))
                    .readLine();
        }
    }
}
