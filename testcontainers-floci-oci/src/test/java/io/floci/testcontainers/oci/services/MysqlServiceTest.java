package io.floci.testcontainers.oci.services;

import com.oracle.bmc.mysql.DbSystemClient;
import com.oracle.bmc.mysql.MysqlaasClient;
import com.oracle.bmc.mysql.WorkRequestsClient;
import com.oracle.bmc.mysql.model.CreateDbSystemDetails;
import com.oracle.bmc.mysql.model.DbSystem;
import com.oracle.bmc.mysql.model.DbSystemEndpoint;
import com.oracle.bmc.mysql.model.ShapeSummary;
import com.oracle.bmc.mysql.model.WorkRequestOperationStatus;
import com.oracle.bmc.mysql.requests.CreateDbSystemRequest;
import com.oracle.bmc.mysql.requests.DeleteDbSystemRequest;
import com.oracle.bmc.mysql.requests.GetDbSystemRequest;
import com.oracle.bmc.mysql.requests.GetWorkRequestRequest;
import com.oracle.bmc.mysql.requests.ListShapesRequest;
import io.floci.testcontainers.oci.FlociOciContainer;
import io.floci.testcontainers.oci.TestNetworks;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class MysqlServiceTest extends AbstractServiceTest {

    @Test
    void shouldListShapes() {
        try (MysqlaasClient catalog = client(MysqlaasClient.builder())) {
            var shapes = catalog.listShapes(ListShapesRequest.builder()
                    .compartmentId(tenancyId())
                    .build()).getItems();

            assertThat(shapes).extracting(ShapeSummary::getName).contains("MySQL.2");
        }
    }

    @Test
    void shouldCreateMockedDbSystem() {
        try (FlociOciContainer mocked = new FlociOciContainer(IMAGE)
                .withMysqlConfig(c -> c.mock(true))) {
            mocked.start();

            try (DbSystemClient dbSystems = client(mocked, DbSystemClient.builder());
                 WorkRequestsClient workRequests = client(mocked, WorkRequestsClient.builder())) {
                DbSystem dbSystem = createDbSystem(dbSystems, workRequests, mocked);

                assertThat(dbSystem.getLifecycleState()).isEqualTo(DbSystem.LifecycleState.Active);
            }
        }
    }

    @Test
    void shouldRunDbSystemInMysqlContainer() {
        // a dedicated container: while Floci OCI runs in a container, the DB system's endpoint is the MySQL
        // container's name unless the published host port is requested
        try (FlociOciContainer container = new FlociOciContainer(IMAGE)
                .withEnv("FLOCI_OCI_DOCKER_ENDPOINT_MODE", "published")) {
            container.start();

            try (DbSystemClient dbSystems = client(container, DbSystemClient.builder());
                 WorkRequestsClient workRequests = client(container, WorkRequestsClient.builder())) {
                DbSystem dbSystem = createDbSystem(dbSystems, workRequests, container);
                try {
                    assertThat(dbSystem.getLifecycleState()).isEqualTo(DbSystem.LifecycleState.Active);
                    DbSystemEndpoint endpoint = dbSystem.getEndpoints().get(0);
                    // the MySQL container is published by Floci OCI on the Docker host
                    assertThat(endpoint.getPort()).isBetween(
                            container.getMysqlConfig().getBasePort(), container.getMysqlConfig().getMaxPort());
                    assertThat(isListening(container.getHost(), endpoint.getPort())).isTrue();
                } finally {
                    dbSystems.deleteDbSystem(DeleteDbSystemRequest.builder().dbSystemId(dbSystem.getId()).build());
                }
            }
        }
    }

    /**
     * Creation runs in the background: the DB system becomes {@code ACTIVE} and its work request
     * {@code SUCCEEDED} once MySQL accepts connections (at once in mock mode).
     */
    private static DbSystem createDbSystem(DbSystemClient dbSystems, WorkRequestsClient workRequests,
                                           FlociOciContainer container) {
        var created = dbSystems.createDbSystem(CreateDbSystemRequest.builder()
                .createDbSystemDetails(CreateDbSystemDetails.builder()
                        .compartmentId(container.getTenancyId())
                        .displayName("mysql-" + System.nanoTime())
                        .shapeName("MySQL.2")
                        .subnetId(TestNetworks.create(container).subnetId())
                        .mysqlVersion("8.4")
                        .adminUsername("admin_user")
                        .adminPassword("BEstrO0ng_#11")
                        .build())
                .build());

        await().atMost(Duration.ofMinutes(5)).pollInterval(Duration.ofSeconds(1)).until(() -> workRequests
                .getWorkRequest(GetWorkRequestRequest.builder().workRequestId(created.getOpcWorkRequestId()).build())
                .getWorkRequest().getStatus(), status -> status != WorkRequestOperationStatus.InProgress
                && status != WorkRequestOperationStatus.Accepted);
        return dbSystems.getDbSystem(GetDbSystemRequest.builder().dbSystemId(created.getDbSystem().getId()).build())
                .getDbSystem();
    }

    private static boolean isListening(String host, int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 2000);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
