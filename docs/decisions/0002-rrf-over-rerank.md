# ADR 0002: Use ES Native RRF Instead of Cross-Encoder Reranking

## Status
Accepted (cross-encoder deferred to Phase 4+ stretch)

## Context
Hybrid search (BM25 + kNN) produces two ranked lists that must be merged. Options:
1. **RRF (Reciprocal Rank Fusion):** Elasticsearch 8.8+ native `rank: { rrf: {} }`. Score: `1 / (k + rank_i)` summed across lists.
2. **Cross-encoder reranker:** A separate model (e.g., `ms-marco-MiniLM-L-6-v2`) scores each (query, document) pair. More accurate but requires an additional service (e.g., FastAPI + HuggingFace Transformers).

## Decision
Use ES native RRF for MVP. No additional service or model download required.

## Consequences
- RRF is well-studied and production-used at major companies; it is not a toy approximation.
- If reranking quality is insufficient after Phase 4 demo testing, add a cross-encoder service in Phase 4+.
- The `HybridSearcher` interface is decoupled from fusion strategy — swapping in a reranker is a single-class change.
