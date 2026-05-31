package io.loglense.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Map;

public record LogEvent(
        @JsonProperty("@timestamp") @NotNull Instant timestamp,
        @NotBlank String service,
        @NotBlank String level,
        @JsonProperty("trace_id") String traceId,
        @NotBlank String message,
        Map<String, Object> attributes
) {
    public LogEvent {
        if (attributes == null) attributes = Map.of();
        if (traceId == null) traceId = "";
    }
}
