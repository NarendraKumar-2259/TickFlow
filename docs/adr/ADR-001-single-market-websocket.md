# ADR-001: One WebSocket for all market data

- **Status:** Accepted (implementation in Phase 1)
- **Date:** 2026-12-07

## Context

Several screens need live market data at once: the Watchlist needs `@miniTicker` for about
20 symbols, Symbol detail needs `@depth@100ms` and `@trade` for one symbol. Binance limits
each connection to 5 incoming control messages per second and closes every connection after
24 hours. Opening a socket per screen would multiply handshakes, reconnect logic and rate-limit
budgets, and would make the "reconnecting" state differ from screen to screen.

## Decision

The app keeps exactly one market-data WebSocket (combined-stream endpoint). Screens never
open sockets; they call `MarketSocket.acquire(streams)` and get a handle. A ref-counted
`SubscriptionManager` sends `SUBSCRIBE` when a stream's count goes from 0 to 1 and
`UNSUBSCRIBE` when it returns to 0. Control messages are batched and rate-limited to 4/s.
After every reconnect, all streams with a non-zero count are resubscribed.

## Consequences

- One connection state for the whole app, so one banner and one Diagnostics view.
- Navigating between screens is cheap: overlapping streams are never torn down and re-added.
- The subscription manager is a single point of failure and needs thorough tests
  (drop, reconnect, resubscribe, ref counts never negative).
