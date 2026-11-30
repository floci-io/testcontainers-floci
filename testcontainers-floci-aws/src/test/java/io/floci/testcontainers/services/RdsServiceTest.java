package io.floci.testcontainers.services;

import org.junit.jupiter.api.*;
import software.amazon.awssdk.retries.api.BackoffStrategy;
import software.amazon.awssdk.services.rds.RdsClient;
import software.amazon.awssdk.services.rds.model.DBInstance;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RdsServiceTest extends AbstractServiceTest {

    private static final String DB_NAME = "testdb";
    private static final String MASTER_USER = "admin";
    private static final String MASTER_PASSWORD = "password123";

    static RdsClient rds;

    static String dbId;

    @BeforeAll
    static void setUp() {
        dbId = "test-pg-" + System.currentTimeMillis();
        rds = client(RdsClient.builder());
    }

    @Test
    @Order(1)
    void shouldDescribeDbInstances() {
        List<DBInstance> instances = rds.describeDBInstances().dbInstances();

        assertThat(instances).isEmpty();
    }

    @Test
    @Order(2)
    void shouldDescribeDbClusters() {
        var clusters = rds.describeDBClusters().dbClusters();

        assertThat(clusters).isNotNull();
    }

    @Test
    @Order(3)
    void shouldCreateDbInstance() {
        rds.createDBInstance(b -> b
                .dbInstanceIdentifier(dbId)
                .dbName(DB_NAME)
                .dbInstanceClass("db.t3.micro")
                .engine("postgres")
                .masterUsername(MASTER_USER)
                .masterUserPassword(MASTER_PASSWORD));

        // floci/floci 2.6.0+ answers "creating" until the database is up, as RDS does, so poll every two seconds
        // instead of the waiter's default 30 seconds.
        rds.waiter().waitUntilDBInstanceAvailable(b -> b.dbInstanceIdentifier(dbId),
                c -> c.waitTimeout(Duration.ofMinutes(3))
                        .backoffStrategyV2(BackoffStrategy.fixedDelay(Duration.ofSeconds(2))));

        DBInstance instance = rds.describeDBInstances(b -> b.dbInstanceIdentifier(dbId)).dbInstances().get(0);
        assertThat(instance.endpoint()).isNotNull();
        assertThat(instance.endpoint().address()).isEqualTo(floci.getHost());
        assertThat(instance.endpoint().port())
                .isEqualTo(floci.getMappedPort(floci.getRdsConfig().getProxyBasePort()));
        assertThat(instance.engine()).isEqualTo("postgres");
    }

    @Test
    @Order(4)
    void shouldConnectViaJdbc() throws Exception {
        DBInstance instance = rds.describeDBInstances(b -> b.dbInstanceIdentifier(dbId)).dbInstances().get(0);
        String jdbcUrl = String.format("jdbc:postgresql://%s:%d/%s?sslmode=disable",
                instance.endpoint().address(), instance.endpoint().port(), DB_NAME);

        // Wait for the database to be reachable
        await().atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofSeconds(1))
                .ignoreExceptions()
                .untilAsserted(() -> {
                    try (Connection conn = DriverManager.getConnection(jdbcUrl, MASTER_USER, MASTER_PASSWORD)) {
                        assertThat(conn.isValid(1)).isTrue();
                    }
                });

        try (Connection conn = DriverManager.getConnection(jdbcUrl, MASTER_USER, MASTER_PASSWORD);
             Statement stmt = conn.createStatement()) {

            stmt.execute("CREATE TABLE test_table (id SERIAL PRIMARY KEY, name VARCHAR(100))");
            stmt.execute("INSERT INTO test_table (name) VALUES ('hello from floci')");

            try (ResultSet rs = stmt.executeQuery("SELECT name FROM test_table")) {
                assertThat(rs.next()).isTrue();
                assertThat(rs.getString("name")).isEqualTo("hello from floci");
            }
        }
    }

    @Test
    @Order(5)
    void shouldDeleteDbInstance() {
        rds.deleteDBInstance(b -> b.dbInstanceIdentifier(dbId));
        assertThat(rds.describeDBInstances().dbInstances()).isEmpty();
    }
}
