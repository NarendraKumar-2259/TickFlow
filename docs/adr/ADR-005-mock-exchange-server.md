# ADR-005: A mock exchange server instead of the Binance testnet

- **Status:** Accepted (skeleton in Phase 0, complete in Phase 3)
- **Date:** 2026-12-07

## Context

Placing orders on the Binance spot testnet requires signing requests with an API secret.
Anything shipped in an APK can be extracted, so the secret would leak. The testnet also
offers no way to inject the failures this project needs to prove correctness
(commit-then-drop, latency, 500s, socket drops).

## Decision

TickFlow places orders against its own Ktor server (`mockserver/`). It keeps state in memory,
implements idempotency keys, matches orders against real Binance trade prices (with a
random-walk fallback offline), broadcasts order updates over a WebSocket, and exposes chaos
controls through `/admin/chaos`. Market data still comes from Binance's public, keyless
streams.

## Consequences

- No secret ever ships in the app.
- Failure modes can be reproduced on demand and in automated tests.
- The server is part of the project and needs its own tests; fills are realistic in price
  but not in liquidity.
