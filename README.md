# Sentinel Queue

A resume-ready Java 21 distributed task processor modeled around platform observability concerns. A coordinator assigns work to independent HTTP workers, records worker health and task state, and safely recovers tasks when a worker dies mid-job.

## What it demonstrates

- **Concurrency:** synchronized state transitions, scheduled lease reaper, and independent heartbeat threads.
- **Distributed systems:** pull workers, time-bounded leases, at-least-once delivery, retries, stale-worker protection, and explicit failure recovery.
- **Observability:** task and worker dashboard, recent event stream, health endpoint, and Prometheus-style metrics.
- **Operations:** Docker Compose scales workers with `--scale worker=3`; `FAIL_MID_TASK=true` demonstrates recovery.

## Architecture

```text
worker N -- claim / heartbeat / complete --> coordinator (task leases + reaper)
worker N <-- leased task / status -------- coordinator --> dashboard / metrics
```

Tasks transition `QUEUED → RUNNING → COMPLETED`. A claim grants a lease. Heartbeats extend it; if the worker exits, the lease expires and the reaper returns the task to the queue (or marks it failed once retry budget is exhausted). Completion must carry the current worker ID and lease token, so a stale worker cannot commit recovered work.

## Run

Requires JDK 21. Maven and Gradle are not required.

```bash
make test
make run-coordinator
# separate terminal
make run-worker
```

```bash
curl -X POST http://localhost:8080/api/tasks -H 'Content-Type: application/json' \
  -d '{"payload":"rebuild-consumer-lag-report","maxAttempts":3}'
curl http://localhost:8080/api/dashboard
curl http://localhost:8080/metrics
```

For containers:

```bash
docker compose up --build --scale worker=3
```

## Resume bullets

- Built a Java 21 distributed job processor using HTTP workers, task leases, heartbeats, and automatic recovery from worker failure.
- Implemented thread-safe scheduling and at-least-once processing with retry budgets, duplicate-completion protection, and lease-expiry requeueing.
- Added operational visibility through REST management endpoints, Prometheus-style metrics, health checks, event history, and Docker Compose worker scaling.
