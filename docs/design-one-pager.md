# Sentinel Queue — Design One-Pager

The coordinator owns in-memory task state and workers pull one job at a time over HTTP. Leasing makes a worker failure detectable without a direct process monitor: an expired lease is requeued, while the active token prevents stale completion. This is deliberately at-least-once delivery; production handlers should use idempotency keys. A production evolution would persist task transitions in Kafka or a database and shard coordinator ownership.
