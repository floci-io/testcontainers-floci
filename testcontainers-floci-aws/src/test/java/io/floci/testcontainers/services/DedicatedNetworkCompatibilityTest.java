package io.floci.testcontainers.services;

import io.floci.testcontainers.FlociContainer;
import io.floci.testcontainers.core.testing.NetworkCompatibility;
import io.floci.testcontainers.core.testing.TestImages;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.rds.RdsClient;

import java.net.URI;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;

@Tag("integration")
class DedicatedNetworkCompatibilityTest {
    @Test
    void legacyRdsChildJoinsTheDedicatedNetwork() {
        try (FlociContainer floci = new FlociContainer(TestImages.preContractImage(FlociContainer.DESCRIPTOR))
                .disableAllServices().withRdsConfig(config -> config.enabled(true).mock(false)).withDedicatedNetwork()) {
            floci.start();
            Set<String> before = NetworkCompatibility.containerIds();
            String id = "network-" + UUID.randomUUID().toString().substring(0, 8);
            try (RdsClient rds = RdsClient.builder().endpointOverride(URI.create(floci.getEndpoint()))
                    .region(Region.US_EAST_1).credentialsProvider(StaticCredentialsProvider.create(
                            AwsBasicCredentials.create("test", "test"))).build()) {
                rds.createDBInstance(config -> config.dbInstanceIdentifier(id).dbName("networktest")
                        .dbInstanceClass("db.t3.micro").engine("postgres").masterUsername("admin")
                        .masterUserPassword("testpassword"));
                try {
                    rds.waiter().waitUntilDBInstanceAvailable(config -> config.dbInstanceIdentifier(id),
                            config -> config.waitTimeout(Duration.ofMinutes(3)));
                    NetworkCompatibility.assertNewChildrenUseNetwork(before, floci,
                            image -> image.contains("postgres"));
                } finally {
                    rds.deleteDBInstance(config -> config.dbInstanceIdentifier(id));
                }
            }
        }
    }
}
