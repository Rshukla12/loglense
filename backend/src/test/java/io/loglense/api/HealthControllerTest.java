package io.loglense.api;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.annotation.MockBean;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.elasticsearch.ElasticsearchContainer;
import org.testcontainers.utility.DockerImageName;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@MicronautTest
class HealthControllerTest {

    static ElasticsearchContainer esContainer = new ElasticsearchContainer(
            DockerImageName.parse("docker.elastic.co/elasticsearch/elasticsearch:8.15.3")
                    .asCompatibleSubstituteFor("docker.elastic.co/elasticsearch/elasticsearch")
    ).withEnv("xpack.security.enabled", "false");

    static WireMockServer wireMock = new WireMockServer(9999);

    @BeforeAll
    static void startContainers() {
        esContainer.start();
        System.setProperty("elasticsearch.host", esContainer.getHost());
        System.setProperty("elasticsearch.port", String.valueOf(esContainer.getMappedPort(9200)));
        wireMock.start();
        wireMock.stubFor(WireMock.get("/api/tags").willReturn(WireMock.okJson("{\"models\":[]}")));
    }

    @AfterAll
    static void stopContainers() {
        esContainer.stop();
        wireMock.stop();
    }

    @Inject
    @Client("/")
    HttpClient client;

    @Test
    void healthReturnsUpForElasticsearch() {
        @SuppressWarnings("unchecked")
        var response = client.toBlocking().retrieve(HttpRequest.GET("/api/health"), Map.class);
        assertThat(response.get("elasticsearch").toString()).startsWith("UP");
    }

    @Test
    void healthReturnsUpForOllama() {
        @SuppressWarnings("unchecked")
        var response = client.toBlocking().retrieve(HttpRequest.GET("/api/health"), Map.class);
        assertThat(response.get("ollama").toString()).isEqualTo("UP");
    }
}
