# TickFlow

Live crypto market data on Android, with simulated orders that never duplicate.

TickFlow streams real-time prices and order books from Binance's public feeds over a single
WebSocket and lets you place simulated orders against a small mock exchange server. The point
is the engineering: high-frequency data without jank, exactly-once orders under network
failure, measured performance, and a clean modular architecture.

> Work in progress. See [docs/PROGRESS.md](docs/PROGRESS.md) for what is built so far and
> [docs/SPEC.md](docs/SPEC.md) for the full design.

## Stack

Kotlin, Jetpack Compose (Material 3), Hilt, Coroutines/Flow, OkHttp WebSockets, Retrofit,
kotlinx.serialization, Room, WorkManager, Ktor (mock server), Macrobenchmark.

## Design decisions

- [ADR-001](docs/adr/ADR-001-single-market-websocket.md): one WebSocket for all market data
- [ADR-002](docs/adr/ADR-002-fixed-point-money.md): fixed-point `Long` for money
- [ADR-003](docs/adr/ADR-003-outbox-and-idempotency.md): outbox and idempotency keys for orders
- [ADR-004](docs/adr/ADR-004-server-wins-reconciliation.md): the server wins during reconciliation
- [ADR-005](docs/adr/ADR-005-mock-exchange-server.md): a mock exchange server instead of the testnet
- [ADR-006](docs/adr/ADR-006-ui-never-sees-raw-tick-rate.md): the UI never sees the raw tick rate

## Modules

| Module | Role |
|---|---|
| `app` | Activity, navigation graph, DI root |
| `core:model` | Pure Kotlin domain types and logic |
| `core:common` | Pure Kotlin utilities |
| `core:network` | Binance socket and REST, mock-server API |
| `core:database` | Room |
| `core:data` | Repositories and background work |
| `core:designsystem` | Theme and components |
| `core:testing` | Test fakes and rules |
| `feature:watchlist`, `feature:symbol`, `feature:order` | Screens |
| `benchmark` | Macrobenchmark and Baseline Profile |
| `mockserver` | Ktor mock exchange |

## Running

Requirements: JDK 21 and the Android SDK (platform 36).

```sh
./gradlew :app:installDebug        # the app
./gradlew :mockserver:run          # the mock exchange on port 8080
./gradlew build                    # build, lint, unit tests
./gradlew ktlintCheck detekt       # style and static analysis
```

The emulator reaches the mock server at `http://10.0.2.2:8080`. Override it with
`-Ptickflow.mockServerUrl=...`.

## Metrics

Filled in with measured numbers as each phase lands.
