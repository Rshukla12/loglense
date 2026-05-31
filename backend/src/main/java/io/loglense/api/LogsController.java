package io.loglense.api;

import io.loglense.model.LogEvent;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.annotation.Status;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

@Controller("/api/logs")
public class LogsController {

    @Post
    @Status(HttpStatus.ACCEPTED)
    public Map<String, Object> ingest(@Body @Valid LogEvent event) {
        // Phase 2: wire to LogIndexer
        return Map.of("accepted", 1, "id", "stub-" + event.timestamp().toEpochMilli());
    }

    @Post("/bulk")
    @Status(HttpStatus.ACCEPTED)
    public Map<String, Object> ingestBulk(@Body List<@Valid LogEvent> events) {
        // Phase 2: wire to LogIndexer bulk path
        return Map.of("accepted", events.size());
    }
}
