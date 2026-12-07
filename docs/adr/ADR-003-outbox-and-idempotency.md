# ADR-003: Outbox and idempotency keys for orders

- **Status:** Accepted (implementation in Phase 3)
- **Date:** 2026-12-07

## Context

Mobile networks fail in the worst place: after the server has committed an order but before
the response reaches the phone. A naive retry then places the order twice. The app can also
be killed at any moment, losing an order that was only held in memory.

## Decision

Placing an order writes the order (status QUEUED) and an outbox row in one Room transaction,
before any network call. The client generates a UUID v4 as both the client order ID and the
`Idempotency-Key`, and never regenerates it. A WorkManager worker drains the outbox; every
retry of the same order sends the same key. The server stores the response per key and
replays it for a repeated request, so a retry after an unknown outcome returns the original
result instead of creating a second order.

## Consequences

- Orders survive process death and offline periods; they land when the network returns.
- Duplicates are impossible as long as the key is reused, which is enforced by tests,
  including a chaos test where the server commits and then drops the connection.
- More moving parts: outbox table, worker, server-side idempotency store with TTL.
