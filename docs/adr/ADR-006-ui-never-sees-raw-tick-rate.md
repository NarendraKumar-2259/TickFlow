# ADR-006: The UI never sees the raw tick rate

- **Status:** Accepted (implementation in Phases 1 and 2)
- **Date:** 2026-12-07

## Context

Market data can arrive at 50+ messages per second. A phone screen refreshes at 60 to 120 Hz,
but a human cannot read a price that changes more than a few times per second, and every
recomposition costs frame time. Parsing JSON on the main thread would cause jank directly.

## Decision

Parsing and mapping happen on the default (CPU) dispatcher. Repositories conflate updates per
symbol and emit at most every 100 ms, so each symbol updates at about 10 per second at most.
UI state is built from immutable, stable models so Compose can skip unchanged rows, and
fast-changing visuals (tick flashes, depth bars) are read inside draw lambdas so they redraw
without recomposing.

## Consequences

- Frame time stays independent of the inbound message rate.
- A price can be up to about 100 ms old on screen, which is invisible to a person.
- Throughput and jank are measured, not assumed: parse-time samples in Diagnostics,
  FrameTimingMetric in the benchmark module.
