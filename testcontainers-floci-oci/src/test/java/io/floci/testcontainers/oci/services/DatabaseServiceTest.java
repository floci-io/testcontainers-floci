package io.floci.testcontainers.oci.services;

import com.oracle.bmc.database.DatabaseClient;
import com.oracle.bmc.database.model.AutonomousDatabase;
import com.oracle.bmc.database.model.AutonomousDatabaseSummary;
import com.oracle.bmc.database.model.CreateAutonomousDatabaseBase;
import com.oracle.bmc.database.model.CreateAutonomousDatabaseDetails;
import com.oracle.bmc.database.model.GenerateAutonomousDatabaseWalletDetails;
import com.oracle.bmc.database.requests.CreateAutonomousDatabaseRequest;
import com.oracle.bmc.database.requests.GenerateAutonomousDatabaseWalletRequest;
import com.oracle.bmc.database.requests.ListAutonomousDatabasesRequest;
import com.oracle.bmc.database.requests.StopAutonomousDatabaseRequest;
import io.floci.testcontainers.oci.FlociOciContainer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Autonomous Databases in mock mode: a real database runs an Autonomous Database Free image of about 12 GB.
 */
class DatabaseServiceTest extends AbstractServiceTest {

    @Test
    void shouldManageMockedAutonomousDatabase() throws IOException {
        try (FlociOciContainer mocked = new FlociOciContainer(IMAGE)
                .disableAllServices()
                .withDatabaseConfig(c -> c.enabled(true).mock(true))) {
            mocked.start();

            try (DatabaseClient database = client(mocked, DatabaseClient.builder())) {
                String dbName = "tcadb" + (System.nanoTime() % 100000);
                AutonomousDatabase created = database.createAutonomousDatabase(CreateAutonomousDatabaseRequest.builder()
                        .createAutonomousDatabaseDetails(CreateAutonomousDatabaseDetails.builder()
                                .compartmentId(mocked.getTenancyId())
                                .dbName(dbName)
                                .displayName(dbName)
                                .adminPassword("Welcome12345#")
                                .computeModel(CreateAutonomousDatabaseBase.ComputeModel.Ecpu)
                                .computeCount(2f)
                                .dataStorageSizeInTBs(1)
                                .dbWorkload(CreateAutonomousDatabaseBase.DbWorkload.Oltp)
                                .dbVersion("19c")
                                .build())
                        .build()).getAutonomousDatabase();

                // without a container, the database is AVAILABLE at once
                assertThat(created.getLifecycleState()).isEqualTo(AutonomousDatabase.LifecycleState.Available);
                assertThat(database.listAutonomousDatabases(ListAutonomousDatabasesRequest.builder()
                        .compartmentId(mocked.getTenancyId())
                        .build()).getItems()).extracting(AutonomousDatabaseSummary::getId).contains(created.getId());
                assertThat(database.stopAutonomousDatabase(StopAutonomousDatabaseRequest.builder()
                        .autonomousDatabaseId(created.getId())
                        .build()).getAutonomousDatabase().getLifecycleState())
                        .isEqualTo(AutonomousDatabase.LifecycleState.Stopped);

                Map<String, String> wallet = unzip(database.generateAutonomousDatabaseWallet(
                        GenerateAutonomousDatabaseWalletRequest.builder()
                                .autonomousDatabaseId(created.getId())
                                .generateAutonomousDatabaseWalletDetails(GenerateAutonomousDatabaseWalletDetails.builder()
                                        .password("WalletPass1")
                                        .generateType(GenerateAutonomousDatabaseWalletDetails.GenerateType.Single)
                                        .build())
                                .build()).getInputStream());
                assertThat(wallet).containsKeys("tnsnames.ora", "sqlnet.ora");
                assertThat(wallet.get("tnsnames.ora")).contains(dbName.toLowerCase() + "_tp = ");
            }
        }
    }

    private static Map<String, String> unzip(InputStream wallet) throws IOException {
        Map<String, String> files = new LinkedHashMap<>();
        try (ZipInputStream in = new ZipInputStream(wallet)) {
            for (ZipEntry entry = in.getNextEntry(); entry != null; entry = in.getNextEntry()) {
                files.put(entry.getName(), new String(in.readAllBytes(), StandardCharsets.UTF_8));
            }
        }
        return files;
    }
}
