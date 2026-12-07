package io.floci.testcontainers.oci.services;

import com.oracle.bmc.apigateway.DeploymentClient;
import com.oracle.bmc.apigateway.GatewayClient;
import com.oracle.bmc.apigateway.model.ApiSpecification;
import com.oracle.bmc.apigateway.model.ApiSpecificationRoute;
import com.oracle.bmc.apigateway.model.CreateDeploymentDetails;
import com.oracle.bmc.apigateway.model.CreateGatewayDetails;
import com.oracle.bmc.apigateway.model.Gateway;
import com.oracle.bmc.apigateway.model.StockResponseBackend;
import com.oracle.bmc.apigateway.requests.CreateDeploymentRequest;
import com.oracle.bmc.apigateway.requests.CreateGatewayRequest;
import io.floci.testcontainers.oci.TestNetworks;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ApiGatewayServiceTest extends AbstractServiceTest {

    @Test
    void shouldRouteRequestToStockResponse() throws Exception {
        try (GatewayClient gateways = client(GatewayClient.builder());
             DeploymentClient deployments = client(DeploymentClient.builder())) {
            Gateway gateway = gateways.createGateway(CreateGatewayRequest.builder()
                    .createGatewayDetails(CreateGatewayDetails.builder()
                            .compartmentId(tenancyId())
                            .endpointType(Gateway.EndpointType.Public)
                            .subnetId(TestNetworks.create(floci).subnetId())
                            .displayName("gateway-" + System.nanoTime())
                            .build())
                    .build()).getGateway();
            assertThat(gateway.getLifecycleState()).isEqualTo(Gateway.LifecycleState.Active);

            deployments.createDeployment(CreateDeploymentRequest.builder()
                    .createDeploymentDetails(CreateDeploymentDetails.builder()
                            .gatewayId(gateway.getId())
                            .compartmentId(tenancyId())
                            .pathPrefix("/tc")
                            .specification(ApiSpecification.builder()
                                    .routes(List.of(ApiSpecificationRoute.builder()
                                            .path("/hello")
                                            .methods(List.of(ApiSpecificationRoute.Methods.Get))
                                            .backend(StockResponseBackend.builder()
                                                    .status(200)
                                                    .body("hello from testcontainers")
                                                    .build())
                                            .build()))
                                    .build())
                            .build())
                    .build());

            // the data plane is served on the Floci OCI endpoint and routes by the gateway's hostname
            String response = get(gateway.getHostname(), "/tc/hello");

            assertThat(response).startsWith("HTTP/1.1 200").endsWith("hello from testcontainers");
        }
    }

    /**
     * Sends a GET request to the Floci OCI endpoint with the given {@code Host} header, which
     * {@link java.net.http.HttpClient} does not allow to set.
     */
    private static String get(String host, String path) throws Exception {
        URI endpoint = URI.create(floci.getEndpoint());
        try (Socket socket = new Socket(endpoint.getHost(), endpoint.getPort())) {
            socket.setSoTimeout(10_000);
            OutputStream out = socket.getOutputStream();
            out.write(("GET " + path + " HTTP/1.1\r\nHost: " + host + "\r\nConnection: close\r\n\r\n")
                    .getBytes(StandardCharsets.US_ASCII));
            out.flush();
            return new String(socket.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
