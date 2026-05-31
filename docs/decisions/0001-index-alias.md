# ADR 0001: Use Index Alias for All Log Index Access

## Status
Accepted

## Context
The log index schema will evolve — Phase 3 adds `dense_vector`, and future phases may change field mappings. Elasticsearch cannot change field types in-place; a reindex to a new index is required.

## Decision
All application code reads from and writes to an alias (`logs-write`, `logs-read`) rather than directly to a concrete index (`logs-v1`, `logs-v2`). The alias is an atomic pointer that can be swapped during reindex with zero downtime.

## Consequences
- Reindex workflow: create `logs-v2`, reindex from `logs-v1`, atomically swap alias, delete `logs-v1`.
- Slightly higher cognitive overhead: developers must understand the alias concept.
- Cannot use `_write_index` shorthand everywhere; alias must always be resolved correctly.
