#!/usr/bin/env bash
# Generates synthetic log events across 5 services and bulk-indexes into Elasticsearch.
# Includes a realistic latency-spike window (14:00 UTC on today's date) for demo queries.
set -euo pipefail

ES_URL="${ES_URL:-http://localhost:9200}"
ALIAS="${ES_ALIAS:-logs-write}"
BATCH_SIZE=500
TOTAL_DOCS="${TOTAL_DOCS:-100000}"
SPIKE_START_EPOCH=$(date -u -d "$(date -u +%Y-%m-%d) 14:00:00" +%s 2>/dev/null \
  || date -u -j -f "%Y-%m-%d %H:%M:%S" "$(date -u +%Y-%m-%d) 14:00:00" +%s)  # macOS fallback

SERVICES=("checkout" "payment" "inventory" "auth" "api-gateway")
LEVELS_NORMAL=("INFO" "INFO" "INFO" "DEBUG" "WARN")
LEVELS_SPIKE=("ERROR" "ERROR" "WARN" "INFO" "ERROR")

normal_messages=(
  "Request completed successfully"
  "Cache hit for key user_session"
  "Processing order request"
  "Token validated"
  "Upstream response received"
  "DB query executed in 12ms"
)

spike_messages=(
  "Connection timeout after 30s to downstream"
  "p99 latency exceeded threshold: 4200ms"
  "Retry attempt 3/3 failed for payment-service"
  "Circuit breaker OPEN for inventory-service"
  "DB connection pool exhausted: 0/50 available"
  "Purchase endpoint elevated p99 detected"
  "Checkout flow degraded, fallback activated"
)

NOW_EPOCH=$(date -u +%s)
START_EPOCH=$((NOW_EPOCH - 86400))  # last 24h

batches=$((TOTAL_DOCS / BATCH_SIZE))
indexed=0

echo "Seeding ${TOTAL_DOCS} logs into ${ES_URL}/${ALIAS} ..."

for ((b=0; b<batches; b++)); do
  payload=""
  for ((i=0; i<BATCH_SIZE; i++)); do
    ts_epoch=$((START_EPOCH + RANDOM % 86400))
    ts=$(date -u -r "$ts_epoch" +"%Y-%m-%dT%H:%M:%SZ" 2>/dev/null \
      || date -u -j -f "%s" "$ts_epoch" +"%Y-%m-%dT%H:%M:%SZ")
    svc="${SERVICES[$((RANDOM % ${#SERVICES[@]}))]}"

    spike_window=$((SPIKE_START_EPOCH + RANDOM % 1800))
    if (( ts_epoch >= SPIKE_START_EPOCH && ts_epoch <= spike_window )); then
      level="${LEVELS_SPIKE[$((RANDOM % ${#LEVELS_SPIKE[@]}))]}"
      msg="${spike_messages[$((RANDOM % ${#spike_messages[@]}))]}"
      latency=$((2000 + RANDOM % 3000))
    else
      level="${LEVELS_NORMAL[$((RANDOM % ${#LEVELS_NORMAL[@]}))]}"
      msg="${normal_messages[$((RANDOM % ${#normal_messages[@]}))]}"
      latency=$((5 + RANDOM % 100))
    fi

    trace_id=$(cat /proc/sys/kernel/random/uuid 2>/dev/null || uuidgen | tr '[:upper:]' '[:lower:]')

    action='{"index":{}}'
    doc=$(printf '{"@timestamp":"%s","service":"%s","level":"%s","trace_id":"%s","message":"%s","attributes":{"latency_ms":%d}}' \
      "$ts" "$svc" "$level" "$trace_id" "$msg" "$latency")
    payload="${payload}${action}"$'\n'"${doc}"$'\n'
  done

  curl -sf -X POST "${ES_URL}/${ALIAS}/_bulk" \
    -H 'Content-Type: application/x-ndjson' \
    --data-binary "$payload" \
    | python3 -c "import sys,json; r=json.load(sys.stdin); print(f'  batch $((b+1))/${batches}: errors={r[\"errors\"]}')"

  indexed=$((indexed + BATCH_SIZE))
done

echo ""
echo "Done. Indexed ${indexed} documents."
echo "Verify: curl -s '${ES_URL}/${ALIAS}/_count' | python3 -m json.tool"
