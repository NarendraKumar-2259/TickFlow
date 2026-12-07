# ADR-004: The server wins during reconciliation

- **Status:** Accepted (implementation in Phase 3)
- **Date:** 2026-12-07

## Context

The local order table can fall behind the server: updates are missed while the order socket
is down, the app is killed mid-send, or a cancel races with a fill. Two sources of truth
cannot both be right.

## Decision

The server is the source of truth for every order it knows about. Reconciliation runs on app
start, on order-socket reconnect and after the send worker finishes. It fetches the server's
orders and applies each one locally as a `ServerSnapshot` event through the order state
machine. The only exception: a snapshot never moves an order out of a terminal state
(FILLED, CANCELLED, REJECTED). A local SENDING order the server has never seen goes back to
QUEUED and is retried with the same idempotency key.

## Consequences

- Local state converges after any failure, without manual repair.
- The state machine must accept snapshots from every non-terminal state; that is a large but
  finite test matrix.
- Order updates carry a per-order `seq`, so stale socket messages cannot undo a newer snapshot.
