package io.loglense.config;

import io.micronaut.context.annotation.ConfigurationProperties;
import jakarta.validation.constraints.NotBlank;

@ConfigurationProperties("ollama")
public record OllamaProperties(
        @NotBlank String url,
        @NotBlank String embedModel,
        @NotBlank String chatModel,
        int contextWindow
) {
    public OllamaProperties {
        if (url == null) url = "http://localhost:11434";
        if (embedModel == null) embedModel = "nomic-embed-text";
        if (chatModel == null) chatModel = "qwen3:8b";
        if (contextWindow == 0) contextWindow = 8192;
    }
}
