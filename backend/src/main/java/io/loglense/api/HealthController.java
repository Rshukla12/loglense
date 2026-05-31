package io.loglense.api;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.loglense.config.OllamaProperties;
import jakarta.inject.Inject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller("/api/health")
public class HealthController {

    private final ElasticsearchClient esClient;
    private final OllamaProperties ollamaProps;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Inject
    public HealthController(ElasticsearchClient esClient, OllamaProperties ollamaProps) {
        this.esClient = esClient;
        this.ollamaProps = ollamaProps;
    }

    @Get
    public Map<String, String> health() {
        Map<String, String> status = new LinkedHashMap<>();
        status.put("elasticsearch", checkElasticsearch());
        status.put("ollama", checkOllama());
        return status;
    }

    private String checkElasticsearch() {
        try {
            var info = esClient.info();
            return "UP (" + info.version().number() + ")";
        } catch (Exception e) {
            return "DOWN: " + e.getMessage();
        }
    }

    private String checkOllama() {
        try {
            var req = HttpRequest.newBuilder(URI.create(ollamaProps.url() + "/api/tags")).GET().build();
            var resp = httpClient.send(req, HttpResponse.BodyHandlers.discarding());
            return resp.statusCode() == 200 ? "UP" : "DOWN (HTTP " + resp.statusCode() + ")";
        } catch (Exception e) {
            return "DOWN: " + e.getMessage();
        }
    }
}
