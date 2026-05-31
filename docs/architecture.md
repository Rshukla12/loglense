# loglense — Architecture

> Living document. Update as the system evolves. Each non-obvious decision has an ADR in `docs/decisions/`.

## Problem

Engineers waste time triaging production incidents because logs, metrics, and traces live in silos. loglense builds a queryable, AI-powered log intelligence layer that answers natural-language questions grounded in real indexed log data.

## System Overview (MVP — Phases 0–4)

```
Client (curl / UI)
        │
        ▼
Micronaut HTTP API  :8080
  ┌─────┴──────────────────────────────────┐
  │  /api/health                           │
  │  /api/logs     (ingest)                │
  │  /api/search   (BM25 | hybrid)         │
  │  /api/answer   (RAG)                   │
  └──────┬────────────────┬────────────────┘
         │                │
         ▼                ▼
  ElasticsearchClient   OllamaClient
         │                │  nomic-embed-text (768-dim)
         ▼                │  qwen3:8b (generation)
  Elasticsearch 8        │
    index: logs-v1 ◄──── reindex-with-embeddings.sh
    alias: logs-write
    (Phase 3: logs-v2 + dense_vector)
```

## Data Flow

### Ingestion (Phases 1–2)
1. `POST /api/logs` or `POST /api/logs/bulk` accepts `LogEvent` JSON.
2. `LogIndexer` bulk-indexes via ES `BulkIngester` with backpressure.
3. Dev/demo: `scripts/seed-logs.sh` generates 100k synthetic events.

### Search (Phases 2–3)
- **BM25 (`mode=bm25`):** Standard ES `match` query on `message` with `service`, `level`, time-range filters + `terms` / `date_histogram` aggregations.
- **Hybrid (`mode=hybrid`):** kNN on `message_embedding` + BM25 fused via ES native RRF (`rank: { rrf: {} }`). See `docs/decisions/0002-rrf-over-rerank.md`.

### RAG Answer (Phase 4)
1. Embed question → `nomic-embed-text` (768-dim vector).
2. Hybrid-search top 20 log events.
3. Build prompt from `prompts/answer.v1.txt` with numbered log excerpts.
4. Stream `qwen3:8b` completion over SSE.
5. Parse `[L#]` citation markers; resolve to log IDs.

## Index Design

Index: `logs-v1` (Phase 2) → `logs-v2` (Phase 3 adds `dense_vector`)
Alias: `logs-write` (write) / `logs-read` (read, Phase 3+)

| Field | Type | Notes |
|---|---|---|
| `@timestamp` | `date` | ISO 8601 |
| `service` | `keyword` | service name |
| `level` | `keyword` | INFO/WARN/ERROR/DEBUG |
| `trace_id` | `keyword` | distributed trace correlation |
| `message` | `text` + `.keyword` subfield | BM25 target |
| `message_embedding` | `dense_vector` (768) | Phase 3; kNN target |
| `attributes` | `flattened` | arbitrary key-value pairs |

ILM: hot 7d (rollover at 50 GB) → delete at 30d.

## Key Design Decisions

- **Index alias over direct index name** → zero-downtime reindex. See `decisions/0001-index-alias.md`.
- **RRF over cross-encoder reranking** → ES native, no extra service. See `decisions/0002-rrf-over-rerank.md`.
- **Prompt as versioned resource file** → prompt changes are code changes, tracked in git, reviewable in PR.
- **Ollama locally** → no cloud API key needed for development; swap for OpenAI/Anthropic via config in production.

## Phase Roadmap

| Phase | Milestone |
|---|---|
| 0 | Repo scaffold, Docker Compose, Gradle build |
| 1 | Micronaut API skeleton (stub endpoints) |
| 2 | ES indexing + BM25 search + aggregations |
| 3 | Vector embeddings + hybrid search (RRF) |
| 4 | Ollama RAG `/answer` endpoint |
| 5 | Kafka log ingestion pipeline + DLQ |
| 6 | OpenTelemetry + Prometheus + Grafana + Jaeger |
| 7 | Kubernetes deployment |
| 8 | Helm charts |
| 9 | ArgoCD GitOps |
| 10 | SonarQube + Testcontainers integration suite |
