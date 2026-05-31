package io.loglense.config;

import io.micronaut.context.annotation.ConfigurationProperties;
import jakarta.validation.constraints.NotBlank;

@ConfigurationProperties("elasticsearch")
public record ElasticsearchProperties(
        @NotBlank String host,
        int port,
        String scheme,
        @NotBlank String indexAlias
) {
    public ElasticsearchProperties {
        if (scheme == null) scheme = "http";
        if (port == 0) port = 9200;
        if (indexAlias == null) indexAlias = "logs-write";
    }
}
