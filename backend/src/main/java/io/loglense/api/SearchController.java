package io.loglense.api;

import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.QueryValue;

import java.util.List;
import java.util.Map;

@Controller("/api/search")
public class SearchController {

    @Get
    public Map<String, Object> search(
            @QueryValue String q,
            @QueryValue(defaultValue = "") String service,
            @QueryValue(defaultValue = "") String level,
            @QueryValue(defaultValue = "now-1h") String from,
            @QueryValue(defaultValue = "now") String to,
            @QueryValue(defaultValue = "bm25") String mode,
            @QueryValue(defaultValue = "0") int offset,
            @QueryValue(defaultValue = "20") int size
    ) {
        // Phase 2: BM25 via LogSearcher; Phase 3: hybrid via HybridSearcher
        return Map.of(
                "total", 0,
                "hits", List.of(),
                "aggregations", Map.of()
        );
    }
}
