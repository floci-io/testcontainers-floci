package io.floci.testcontainers.az.services;

import com.azure.core.credential.AzureKeyCredential;
import com.azure.search.documents.SearchClient;
import com.azure.search.documents.indexes.SearchIndexClient;
import com.azure.search.documents.indexes.SearchIndexClientBuilder;
import com.azure.search.documents.indexes.models.SearchField;
import com.azure.search.documents.indexes.models.SearchFieldDataType;
import com.azure.search.documents.indexes.models.SearchIndex;
import com.azure.search.documents.models.IndexAction;
import com.azure.search.documents.models.IndexActionType;
import com.azure.search.documents.models.IndexDocumentsBatch;
import com.azure.search.documents.models.SearchOptions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.images.RemoteDockerImage;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class SearchServiceTest extends AbstractServiceTest {

    private static final String API_VERSION = "?api-version=2025-05-01";

    private static String servicePath;
    private static SearchIndexClient indexClient;

    @BeforeAll
    static void setUp() {
        // The first query pulls and starts the Solr sidecar and gives up after engineStartTimeoutSeconds. Pull the
        // image up front so a cold image cache doesn't make the query answer 503.
        new RemoteDockerImage(DockerImageName.parse(floci.getSearchConfig().getEngineImage())).get();

        String serviceName = "search-" + UUID.randomUUID().toString().substring(0, 8);
        servicePath = createResourceGroup() + "/providers/Microsoft.Search/searchServices/" + serviceName;

        RestResponse created = rest("PUT", servicePath + API_VERSION, """
                {"location": "eastus", "sku": {"name": "basic"}}
                """);
        assertThat(created.isSuccessful()).as(created.toString()).isTrue();
        RestResponse keys = rest("POST", servicePath + "/listAdminKeys" + API_VERSION, null);
        assertThat(keys.status()).as(keys.toString()).isEqualTo(200);

        // The data plane of a search service is served at <endpoint>/<service>-search; the SDK sends an API key over
        // HTTPS only.
        indexClient = new SearchIndexClientBuilder()
                .endpoint(floci.getHttpsEndpoint() + "/" + serviceName + "-search")
                .credential(new AzureKeyCredential(keys.json().path("primaryKey").asText()))
                .httpClient(httpsClient())
                .buildClient();
    }

    @AfterAll
    static void tearDown() {
        // Deleting the last search service also removes the Solr sidecar.
        if (servicePath != null) {
            rest("DELETE", servicePath + API_VERSION, null);
        }
    }

    @Test
    void shouldCreateIndexAndQueryDocuments() {
        indexClient.createIndex(new SearchIndex("hotels", List.of(
                new SearchField("hotelId", SearchFieldDataType.STRING).setKey(true),
                new SearchField("hotelName", SearchFieldDataType.STRING).setSearchable(true),
                new SearchField("description", SearchFieldDataType.STRING).setSearchable(true))));
        SearchClient searchClient = indexClient.getSearchClient("hotels");

        searchClient.indexDocuments(new IndexDocumentsBatch(
                upload(Map.of("hotelId", "1", "hotelName", "Seaside Inn", "description", "A quiet hotel by the ocean")),
                upload(Map.of("hotelId", "2", "hotelName", "Mountain Lodge", "description", "Cabins high in the alps"))));

        assertThat(indexClient.getIndex("hotels").getFields()).extracting(SearchField::getName)
                .containsExactly("hotelId", "hotelName", "description");
        await().atMost(Duration.ofMinutes(2)).pollInterval(Duration.ofSeconds(1)).untilAsserted(() ->
                assertThat(searchClient.search(new SearchOptions().setSearchText("ocean")).stream()
                        .map(result -> result.getAdditionalProperties().get("hotelName")))
                        .containsExactly("Seaside Inn"));
    }

    private static IndexAction upload(Map<String, Object> document) {
        return new IndexAction().setActionType(IndexActionType.UPLOAD).setAdditionalProperties(document);
    }
}
