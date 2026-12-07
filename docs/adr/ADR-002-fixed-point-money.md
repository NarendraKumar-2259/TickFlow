# ADR-002: Fixed-point Long for prices and quantities

- **Status:** Accepted (implementation in Phase 1)
- **Date:** 2026-12-07

## Context

Prices arrive as decimal strings with up to 8 fractional digits (`"97412.50000000"`).
`Double` cannot represent most of these exactly, so sums, comparisons and order totals drift.
`BigDecimal` is exact but allocates on every operation, and the parse path runs for every
message at 50+ messages per second.

## Decision

Prices and quantities are `Long` values scaled by 10^8, wrapped in `@JvmInline value class`
types (`Price`, `Qty`) so they cannot be mixed up. `Fixed.parse` converts the wire string
straight into the scaled `Long` without `BigDecimal`. Multiplication (price × qty) uses
`Math.multiplyExact` and falls back to `BigInteger` only on overflow. Formatting uses
HALF_EVEN rounding. `Double`/`Float` are allowed only for UI drawing coordinates.

## Consequences

- Exact arithmetic with no allocation on the hot path.
- The range is about ±92 billion at 8 decimals, which is enough for any single price or
  quantity here; products can overflow, hence the guarded multiply.
- Every boundary (JSON, Room, UI) must convert explicitly, which is more code but makes
  every conversion visible and testable.
