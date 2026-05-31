# loglense

AI-powered log intelligence platform. Answers natural-language questions about production incidents by combining Elasticsearch hybrid search (BM25 + vector) with a local LLM.

```
"Why did checkout p99 spike at 14:00 UTC?"
→ streams a grounded answer citing real log lines
```

Demonstrates: Micronaut · Elasticsearch 8 · OpenTelemetry · Kafka · Kubernetes · Helm · ArgoCD · Ollama

---

## Quickstart (5 min)

**Prerequisites:** Docker, Java 21, Gradle 8+

```bash
git clone https://github.com/<your-username>/loglense
cd loglense

# 1. Start ES + Kibana + Ollama, pull models, create index
./scripts/bootstrap.sh

# 2. Start the API
./gradlew :backend:run

# 3. Check health
curl http://localhost:8080/api/health

# 4. Seed 100k synthetic logs
./scripts/seed-logs.sh

# 5. Search
curl 'http://localhost:8080/api/search?q=timeout&service=checkout'

# 6. Ask a question  (Phase 4)
curl -N -X POST http://localhost:8080/api/answer \
  -H 'Content-Type: application/json' \
  -d '{"question":"why did checkout p99 spike around 14:00 UTC?"}'
```

---

## Architecture

See [`docs/architecture.md`](docs/architecture.md).

## Development Roadmap

| Phase | Status | Description |
|---|---|---|
| 0 | ✅ | Repo scaffold, Docker Compose, Gradle |
| 1 | ✅ | Micronaut API skeleton |
| 2 | 🔲 | Elasticsearch indexing + BM25 search |
| 3 | 🔲 | Vector embeddings + hybrid search |
| 4 | 🔲 | Ollama RAG `/answer` |
| 5 | 🔲 | Kafka ingestion pipeline |
| 6 | 🔲 | OpenTelemetry + Prometheus + Grafana |
| 7 | 🔲 | Kubernetes |
| 8 | 🔲 | Helm charts |
| 9 | 🔲 | ArgoCD GitOps |
| 10 | 🔲 | SonarQube quality gates |

## Stack

| Component | Technology |
|---|---|
| API | Micronaut 4, Java 21 |
| Search | Elasticsearch 8 (BM25 + kNN + RRF) |
| LLM | Ollama (nomic-embed-text, qwen3:8b) |
| Streaming | Kafka (Phase 5) |
| Observability | OpenTelemetry + Prometheus + Grafana + Jaeger (Phase 6) |
| Container | Docker |
| Orchestration | Kubernetes + Helm (Phases 7–8) |
| GitOps | ArgoCD (Phase 9) |
| Quality | SonarQube + JaCoCo (Phase 10) |
