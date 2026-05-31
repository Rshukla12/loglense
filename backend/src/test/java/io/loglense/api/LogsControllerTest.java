package io.loglense.api;

import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@MicronautTest
class LogsControllerTest {

    @Inject
    @Client("/")
    HttpClient client;

    @Test
    void ingestValidEventReturns202() {
        var body = Map.of(
                "@timestamp", Instant.now().toString(),
                "service", "checkout",
                "level", "ERROR",
                "message", "Connection timeout after 30s"
        );
        var response = client.toBlocking().exchange(HttpRequest.POST("/api/logs", body));
        assertThat(response.getStatus()).isEqualTo(HttpStatus.ACCEPTED);
    }

    @Test
    void ingestMissingServiceReturns400() {
        var body = Map.of(
                "@timestamp", Instant.now().toString(),
                "level", "ERROR",
                "message", "something"
        );
        assertThatThrownBy(() -> client.toBlocking().exchange(HttpRequest.POST("/api/logs", body)))
                .isInstanceOf(HttpClientResponseException.class)
                .extracting(e -> ((HttpClientResponseException) e).getStatus())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
