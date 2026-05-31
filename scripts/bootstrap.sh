#!/usr/bin/env bash
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ES_URL="${ES_URL:-http://localhost:9200}"
OLLAMA_URL="${OLLAMA_URL:-http://localhost:11434}"
INDEX_NAME="logs-v1"
ALIAS_NAME="logs-write"

echo "==> Starting infra (ES + Kibana + Ollama)..."
docker compose -f "$REPO_ROOT/docker/docker-compose.yml" --profile all up -d

echo "==> Waiting for Elasticsearch..."
until curl -sf "${ES_URL}/_cluster/health?wait_for_status=yellow&timeout=5s" > /dev/null; do
  echo "   ES not ready, retrying in 5s..."
  sleep 5
done
echo "   Elasticsearch ready."

echo "==> Creating ILM policy..."
curl -sf -X PUT "${ES_URL}/_ilm/policy/logs-policy" \
  -H 'Content-Type: application/json' -d '{
    "policy": {
      "phases": {
        "hot":    { "min_age": "0ms", "actions": { "rollover": { "max_age": "7d", "max_size": "50gb" } } },
        "delete": { "min_age": "30d", "actions": { "delete": {} } }
      }
    }
  }' | jq -r '.acknowledged'

echo "==> Creating index template..."
curl -sf -X PUT "${ES_URL}/_index_template/logs-template" \
  -H 'Content-Type: application/json' -d '{
    "index_patterns": ["logs-*"],
    "template": {
      "settings": {
        "number_of_shards": 1,
        "number_of_replicas": 0,
        "index.lifecycle.name": "logs-policy",
        "index.lifecycle.rollover_alias": "'"${ALIAS_NAME}"'"
      },
      "mappings": {
        "properties": {
          "@timestamp":       { "type": "date" },
          "service":          { "type": "keyword" },
          "level":            { "type": "keyword" },
          "trace_id":         { "type": "keyword" },
          "message":          { "type": "text", "analyzer": "standard",
                                "fields": { "keyword": { "type": "keyword", "ignore_above": 512 } } },
          "attributes":       { "type": "flattened" }
        }
      }
    },
    "composed_of": [],
    "priority": 200
  }' | jq -r '.acknowledged'

echo "==> Creating index ${INDEX_NAME} with alias ${ALIAS_NAME}..."
existing=$(curl -sf "${ES_URL}/${INDEX_NAME}" -o /dev/null -w "%{http_code}" || true)
if [ "$existing" = "404" ]; then
  curl -sf -X PUT "${ES_URL}/${INDEX_NAME}" \
    -H 'Content-Type: application/json' -d '{
      "aliases": { "'"${ALIAS_NAME}"'": { "is_write_index": true } }
    }' | jq -r '.acknowledged'
else
  echo "   Index ${INDEX_NAME} already exists, skipping."
fi

echo "==> Waiting for Ollama..."
until curl -sf "${OLLAMA_URL}/api/tags" > /dev/null; do
  echo "   Ollama not ready, retrying in 5s..."
  sleep 5
done
echo "   Ollama ready."

echo "==> Pulling embedding model (nomic-embed-text)..."
curl -sf -X POST "${OLLAMA_URL}/api/pull" \
  -H 'Content-Type: application/json' \
  -d '{"name":"nomic-embed-text"}' | tail -1 | jq -r '.status'

echo "==> Pulling chat model (qwen3:8b) — this may take a few minutes..."
curl -sf -X POST "${OLLAMA_URL}/api/pull" \
  -H 'Content-Type: application/json' \
  -d '{"name":"qwen3:8b"}' | tail -1 | jq -r '.status'

echo ""
echo "Bootstrap complete."
echo "  Elasticsearch:  ${ES_URL}"
echo "  Kibana:         http://localhost:5601"
echo "  Ollama:         ${OLLAMA_URL}"
echo ""
echo "Run the app:  ./gradlew :backend:run"
echo "Seed logs:    ./scripts/seed-logs.sh"
