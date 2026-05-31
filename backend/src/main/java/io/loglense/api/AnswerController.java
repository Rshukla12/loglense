package io.loglense.api;

import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.annotation.Produces;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;
import java.util.Map;

@Controller("/api/answer")
public class AnswerController {

    public record AnswerRequest(
            @NotBlank String question,
            String timeRangeFrom,
            String timeRangeTo,
            List<String> services
    ) {}

    @Post
    @Produces(MediaType.APPLICATION_JSON)
    public Map<String, Object> answer(@Body @Valid AnswerRequest req) {
        // Phase 4: wire to AnswerService
        return Map.of(
                "answer", "Phase 4 not yet implemented",
                "citations", List.of()
        );
    }
}
