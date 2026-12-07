# TickFlow: Engineering Specification

> **How to use this document:** Build the project it describes phase by phase (section 12), following the working rules in section 13. The visual source of truth is `docs/design/TickFlow_Screens.html`; match it closely. When something here is ambiguous or conflicts with what you find while building, stop and ask instead of guessing.

---

## 1. Product summary

**TickFlow** is an Android app that streams live crypto market data and lets the user place simulated orders against a small mock exchange server. It is a portfolio project. Its purpose is to demonstrate production-grade Android engineering:

- real-time data at high frequency over WebSockets
- correctness under failure (no duplicate orders, ever)
- a polished, modern Compose UI
- measured performance (Macrobenchmark, Baseline Profiles)
- clean modular architecture, tests and CI

**Non-goals:** real money, real brokerage, login/auth, charting libraries, light theme (optional stretch), tablets.

### 1.1 Screens (see the HTML design)

| # | Screen | Key elements |
|---|---|---|
| 01 | Watchlist (start) | Portfolio card, filter chips (Favorites / USDT / Gainers), live/latency pill, coin rows with sparkline, price, 24h change pill, tick flash, floating nav bar (Markets / Orders / Portfolio) |
| 01b | Watchlist, reconnecting | Amber banner "Reconnecting… attempt N · retrying in X s" with a countdown bar; stale rows dimmed, no flashes |
| 02 | Symbol detail | Back, coin title, favorite star; big price + change; 1D chart with glow, dashed last-price line, H/L labels; timeframe toggle (1H/1D/1W/1M/1Y); tabs (Order book / Trades / Info); two-column order book with depth bars; bid/ask ratio bar; "Your open order" card; Buy / Sell buttons |
| 03 | Order ticket | Modal bottom sheet over detail: Buy/Sell toggle; Market/Limit/Stop; limit price field with steppers; large amount entry; % slider; summary (total, fee, order ID); "Confirm with fingerprint"; "Safe to retry" note |
| 04 | Orders | Summary tiles (Open / Queued / Filled today); filter chips; Active section (Queued with offline note, Partially filled with progress, Open with Cancel); Today history list; "Order placed" snackbar; nav bar with badge |
| 05 | Portfolio | Placeholder only (stretch goal) |

---

## 2. High-level design (HLD)

### 2.1 System context

```mermaid
flowchart LR
  subgraph Phone["Android app (TickFlow)"]
    UI[Compose UI] --> VM[ViewModels]
    VM --> REPO[Repositories]
    REPO --> WS[MarketSocket<br/>OkHttp WebSocket]
    REPO --> DB[(Room)]
    REPO --> API[OrdersApi<br/>Retrofit]
    REPO --> OWS[OrderUpdatesSocket]
    WM[WorkManager<br/>OrderSendWorker] --> DB
    WM --> API
  end
  WS -- "public market data (no key)" --> BIN[(Binance public streams<br/>wss://data-stream.binance.vision)]
  REPO -- "REST snapshots, klines, 24h" --> BREST[(Binance public REST<br/>api.binance.com /api/v3)]
  API -- "orders + Idempotency-Key" --> MS[Mock exchange server<br/>Ktor]
  OWS -- "order updates" --> MS
  MS -- "last trade prices for fills" --> BIN
```

### 2.2 Key decisions (write each as an ADR in `docs/adr/`)

1. **One WebSocket for all market data.** Streams are multiplexed through a ref-counted subscription manager, and screens subscribe and unsubscribe streams rather than opening sockets.
2. **Fixed-point numbers for money.** Prices and quantities are `Long` values scaled by 10^8, never `Double`. This is exact like `BigDecimal`, but cheap on the hot path.
3. **Outbox + idempotency for orders.** The order intent and a client-generated UUID are persisted *before* any network call. Every retry reuses the same key, and the server deduplicates by key.
4. **The server wins.** On reconnect or app start, local order state is reconciled against the server.
5. **Mock exchange instead of the Binance testnet.** Signing testnet orders needs an API secret, which must never ship in an APK. A server we own also lets us build idempotency and fault injection end to end.
6. **The UI never sees raw tick rate.** Updates are conflated and sampled to about 10 per second per symbol. Parsing happens off the main thread.

### 2.3 Non-functional targets (measure these and record them in the README)

| Metric | Target |
|---|---|
| Sustained inbound market messages | ≥ 50 msg/s with no UI jank |
| Parse time per message (p95, budget phone) | < 0.5 ms |
| Watchlist jank under live ticks | < 1% janky frames (FrameTimingMetric) |
| Cold start improvement from Baseline Profile | measurable; report before → after |
| Reconnect after network returns | < 2 s to the first message |
| Duplicate orders under chaos (100 runs) | **0** |

---

## 3. Tech stack

Use the **latest stable** version of each library, verified when you add it (do not copy versions from memory). Declare everything in `gradle/libs.versions.toml`.

- **Language/build:** Kotlin 2.x, Gradle Kotlin DSL, version catalog, convention plugins in `build-logic/`, KSP (no kapt)
- **Android:** compileSdk 37.1, targetSdk 36, minSdk 26, 16 KB page-size compatible (compileSdk raised from 36 in Phase 0: current stable AndroidX requires it; see PROGRESS.md)
- **UI:** Jetpack Compose (BOM), Material 3, Navigation Compose with type-safe `@Serializable` routes, `collectAsStateWithLifecycle`, kotlinx-collections-immutable
- **DI:** Hilt
- **Async:** Coroutines, Flow
- **Network:** OkHttp (WebSocket + HTTP), Retrofit, kotlinx.serialization
- **Persistence:** Room, DataStore (preferences: favorites, last tab)
- **Background:** WorkManager
- **Security:** androidx.biometric (BiometricPrompt), network security config allowing cleartext **only** to the mock server host in debug
- **Testing:** JUnit 4/5, MockK, Turbine, kotlinx-coroutines-test, OkHttp MockWebServer, Room testing, work-testing, Compose UI test, Robolectric where useful
- **Performance:** Macrobenchmark, Baseline Profile Gradle plugin, JankStats, LeakCanary (debug), StrictMode (debug)
- **Server:** Ktor 3 (Netty), kotlinx.serialization, Ktor WebSockets, Ktor `testApplication` for tests
- **CI:** GitHub Actions

---

## 4. Repository layout

```
TickFlow/
├── README.md
├── docs/
│   ├── SPEC.md                    # this file
│   ├── PROGRESS.md                # updated after every phase
│   ├── adr/                       # ADR-001 … ADR-006
│   └── design/TickFlow_Screens.html
├── build-logic/convention/        # tickflow.android.application / .library / .feature / .compose / .hilt / .jvm.library
├── gradle/libs.versions.toml
├── app/                           # MainActivity, NavHost, DI graph, Application, process lifecycle hooks
├── core/
│   ├── model/                     # PURE KOTLIN (JVM). Domain types, Fixed-point math, OrderStateMachine, OrderBook
│   ├── common/                    # Dispatcher qualifiers, Clock, Result/AppError, Backoff, RateLimiter (pure Kotlin)
│   ├── network/                   # MarketSocket, SubscriptionManager, DTOs, mappers, OrdersApi, OrderUpdatesSocket, NetworkMonitor
│   ├── database/                  # Room DB, entities, DAOs, migrations
│   ├── data/                      # MarketRepository, OrderBookRepository, OrderRepository, OutboxProcessor, OrderSendWorker
│   ├── designsystem/              # Theme, tokens, typography, reusable components (section 9)
│   └── testing/                   # Fakes, MainDispatcherRule, fixtures, FakeMarketSocket
├── feature/
│   ├── watchlist/
│   ├── symbol/                    # detail, chart, order book, trades
│   └── order/                     # ticket sheet + orders list
├── benchmark/                     # Macrobenchmark + Baseline Profile generator
└── mockserver/                    # Ktor JVM app
```

**Dependency rules:** `feature:*` → `core:data`, `core:designsystem`, `core:model`. Features never depend on each other or on `core:network`/`core:database`. `core:model` and `core:common` have zero Android dependencies.

### 4.1 Build types

| Build type | Market data | Orders |
|---|---|---|
| `debug` | Real Binance streams | Mock server at `BuildConfig.MOCK_SERVER_URL` (default `http://10.0.2.2:8080` for the emulator) |
| `benchmark` | `FakeMarketSocket` emitting synthetic ticks at a fixed configurable rate (deterministic, offline) | Fake |
| `release` | Real | Mock server URL from Gradle property |

---

## 5. Low-level design: core:model and core:common

### 5.1 Fixed-point numbers

```kotlin
@JvmInline value class Price(val raw: Long)      // scaled by 1e8
@JvmInline value class Qty(val raw: Long)        // scaled by 1e8

object Fixed {
    const val SCALE = 100_000_000L
    fun parse(s: String): Long                    // "97412.50000000" -> 9741250000000; no BigDecimal, no allocation beyond the string
    fun format(raw: Long, decimals: Int, grouping: Boolean = true): String
    fun mulToQuote(price: Price, qty: Qty): Long  // overflow-safe: Math.multiplyExact, fall back to BigInteger only on overflow
}
```
Unit-test: parse/format round trips, 8 decimals, leading zeros, grouping, rounding mode (HALF_EVEN), overflow guard.

### 5.2 Market types

```kotlin
@JvmInline value class Symbol(val value: String)          // "BTCUSDT"
data class Ticker(val symbol: Symbol, val last: Price, val open24h: Price, val high24h: Price,
                  val low24h: Price, val quoteVolume24h: Long, val eventTimeMs: Long) {
    val changeBps: Int get() = /* (last - open) * 10_000 / open */
}
data class Trade(val symbol: Symbol, val id: Long, val price: Price, val qty: Qty, val isBuyerMaker: Boolean, val timeMs: Long)
data class Kline(val openTimeMs: Long, val open: Price, val high: Price, val low: Price, val close: Price)
data class DepthUpdate(val symbol: Symbol, val firstUpdateId: Long /*U*/, val finalUpdateId: Long /*u*/,
                       val bids: List<Level>, val asks: List<Level>)
data class Level(val price: Price, val qty: Qty)
data class OrderBookSnapshot(val symbol: Symbol, val lastUpdateId: Long, val bids: ImmutableList<Level>, val asks: ImmutableList<Level>)
```

### 5.3 Order book (pure Kotlin, exhaustively tested)

```kotlin
class LocalOrderBook(val symbol: Symbol) {
    var lastUpdateId: Long; private set
    private val bids = TreeMap<Long, Long>(reverseOrder())   // price raw -> qty raw
    private val asks = TreeMap<Long, Long>()
    fun reset(snapshot: OrderBookSnapshot)
    fun apply(u: DepthUpdate): ApplyResult      // qty == 0 removes the level
    fun top(n: Int): OrderBookSnapshot          // immutable copy for the UI
}
sealed interface ApplyResult { data object Applied; data object Stale; data class Gap(val expected: Long, val got: Long) }
```

**Sync procedure** (implement exactly as Binance documents it; `OrderBookSyncer` in `core:data`):
1. Subscribe to `<symbol>@depth@100ms` and **buffer** events. Note `U` of the first buffered event.
2. GET `/api/v3/depth?symbol=X&limit=1000`. If the snapshot `lastUpdateId < U(first)`, fetch again.
3. Drop buffered events where `u <= lastUpdateId`. The first applied event must have the snapshot's `lastUpdateId` within its `[U; u]` range (re-check this condition against the current Binance docs when implementing).
4. Apply in order. Every later event must have `U == previous u + 1`; otherwise it is a **gap**: discard the book and go back to step 1. Count resyncs.

States: `Idle → Buffering → Synced ↔ Resyncing`, exposed as a `StateFlow`.

### 5.4 Order domain and state machine

```kotlin
@JvmInline value class ClientOrderId(val value: String)   // UUID v4, generated once, NEVER regenerated
enum class Side { BUY, SELL }
enum class OrderType { MARKET, LIMIT }                    // STOP shown disabled in UI (stretch)
enum class OrderStatus { QUEUED, SENDING, OPEN, PARTIALLY_FILLED, CANCEL_REQUESTED, FILLED, CANCELLED, REJECTED }

data class Order(val clientOrderId: ClientOrderId, val serverOrderId: String?, val symbol: Symbol, val side: Side,
                 val type: OrderType, val limitPrice: Price?, val qty: Qty, val filledQty: Qty, val avgFillPrice: Price?,
                 val status: OrderStatus, val rejectReason: String?, val attempts: Int, val createdAtMs: Long, val updatedAtMs: Long)

sealed interface OrderEvent {
    data object SendStarted; data class Accepted(val serverOrderId: String)
    data class Fill(val filledQty: Qty, val avgPrice: Price, val complete: Boolean)
    data class Rejected(val reason: String); data object TransientFailure
    data object CancelRequested; data object Cancelled; data object UserCancelledBeforeSend
    data class ServerSnapshot(val status: OrderStatus, val filledQty: Qty, val avgPrice: Price?, val serverOrderId: String)
}

object OrderStateMachine {
    fun reduce(order: Order, event: OrderEvent, nowMs: Long): Transition   // pure
}
sealed interface Transition { data class Valid(val order: Order); data class Invalid(val from: OrderStatus, val event: OrderEvent) }
```

**Legal transitions** (everything else is `Invalid` and gets logged):

| From | Event | To |
|---|---|---|
| QUEUED | SendStarted | SENDING |
| QUEUED | UserCancelledBeforeSend | CANCELLED (never sent) |
| SENDING | Accepted | OPEN |
| SENDING | Fill(complete=false/true) | PARTIALLY_FILLED / FILLED (market orders) |
| SENDING | Rejected | REJECTED |
| SENDING | TransientFailure | QUEUED (attempts+1, same key) |
| OPEN, PARTIALLY_FILLED | Fill | PARTIALLY_FILLED / FILLED |
| OPEN, PARTIALLY_FILLED | CancelRequested | CANCEL_REQUESTED |
| CANCEL_REQUESTED | Cancelled | CANCELLED |
| CANCEL_REQUESTED | Fill(complete) | FILLED (fill won the race) |
| any non-terminal | ServerSnapshot | the server's status (**server wins**), unless it is a regression from a terminal state |

FILLED, CANCELLED and REJECTED are terminal. Test every cell, including the races.

### 5.5 core:common utilities

```kotlin
object Backoff {           // "full jitter": random in [0, min(cap, base * 2^attempt)]
    fun delayMs(attempt: Int, baseMs: Long = 1_000, capMs: Long = 30_000, random: Random): Long
}
class TokenBucket(capacity: Int, refillPerSecond: Int, clock: Clock) { suspend fun acquire() }   // used for 5 msg/s outbound limit (use 4/s)
interface Clock { fun nowMs(): Long }
@Qualifier annotation class IoDispatcher;  @Qualifier annotation class DefaultDispatcher
sealed interface AppError { Network; Timeout; Server(code); Business(reason); Unknown(t) }
```

---

## 6. Low-level design: core:network

### 6.1 Binance market data (public, no API key)

- **WebSocket base (market data only):** `wss://data-stream.binance.vision`. Combined streams: `/stream?streams=a/b/c`; every payload is wrapped as `{"stream": "...", "data": {...}}`. Symbols are lowercase in stream names.
- **Streams used:** `<sym>@miniTicker` (watchlist), `<sym>@depth@100ms` (order book), `<sym>@trade` (trades tab, chart tail).
- **Live subscribe/unsubscribe:** `{"method":"SUBSCRIBE","params":[...],"id":N}` and `UNSUBSCRIBE`. Batch the params.
- **Limits and lifecycle to handle:**
  - at most **5 incoming messages per second** per connection (pings, pongs and subscribe messages count), so rate-limit outbound control messages
  - a connection is **closed after 24 hours**
  - the server may send a `serverShutdown` event: reconnect proactively
  - the server sends ping frames: OkHttp answers with pongs automatically; also set `pingInterval` on the client
- **REST (public):** `GET /api/v3/depth`, `/api/v3/klines`, `/api/v3/ticker/24hr`, `/api/v3/time` (for clock-offset latency estimates).
- **Fallback (document only, implement behind an interface):** if Binance is unreachable on the network, a Coinbase public feed adapter could implement the same `MarketSocket` interface.

### 6.2 MarketSocket

```kotlin
interface MarketSocket {
    val state: StateFlow<ConnectionState>
    val events: SharedFlow<MarketEvent>            // replay = 0, extraBufferCapacity sized; DROP_OLDEST for tickers only
    fun acquire(streams: Set<String>): SubscriptionHandle   // ref-counted; handle.release() unsubscribes when the count hits 0
    fun start(); fun stop()
}
sealed interface ConnectionState {
    data object Disconnected
    data class Connecting(val attempt: Int)
    data class Connected(val sinceMs: Long, val latencyMs: Long?)
    data class Reconnecting(val attempt: Int, val retryAtMs: Long)
}
sealed interface MarketEvent { TickerEvent; DepthEvent; TradeEvent; ServerShutdown }
```

**`OkHttpMarketSocket` behaviour:**
- **One socket.** All active streams are resubscribed after every (re)connect.
- **Reconnect** with `Backoff.delayMs`. Reset the attempt count after a stable connection of 30 s or more. Retry immediately when `NetworkMonitor` reports a new network.
- **Dead-connection detection:** treat "no message for 15 s while streams are active" as dead, and reconnect.
- **Proactive reconnect** about 23.5 h after connect (before the 24 h cutoff), and on `serverShutdown`.
- **Parsing** happens on `@DefaultDispatcher`: decode the wrapper once, route by stream suffix, then map DTO → domain with `Fixed.parse`. Record parse-time samples (see section 10).
- **Lifecycle:** started by a `ProcessLifecycleOwner` observer on `ON_START`; stopped 30 s after `ON_STOP` (cancelled if the app returns).

### 6.3 NetworkMonitor
`ConnectivityManager.registerDefaultNetworkCallback`, exposed as `StateFlow<Boolean>` plus a `SharedFlow<Unit>` for "network changed".

### 6.4 Orders API (mock server)

```kotlin
interface OrdersApi {
    @POST("v1/orders") suspend fun place(@Header("Idempotency-Key") key: String, @Body body: PlaceOrderRequest): Response<OrderDto>
    @GET("v1/orders") suspend fun list(@Query("status") status: String? = null): List<OrderDto>
    @GET("v1/orders/{clientOrderId}") suspend fun get(@Path("clientOrderId") id: String): Response<OrderDto>
    @DELETE("v1/orders/{clientOrderId}") suspend fun cancel(@Path("clientOrderId") id: String): Response<OrderDto>
    @GET("v1/account") suspend fun account(): AccountDto
}
```
`OrderUpdatesSocket`: WebSocket at `/v1/order-updates` that emits `OrderUpdateDto(clientOrderId, serverOrderId, status, filledQty, avgPrice, seq, ts)`. Drop any update whose `seq` is ≤ the last seen `seq` for that order.

---

## 7. Low-level design: core:database and core:data

### 7.1 Room schema

```kotlin
@Entity(tableName = "orders", indices = [Index("status"), Index("createdAtMs")])
data class OrderEntity(@PrimaryKey val clientOrderId: String, val serverOrderId: String?, val symbol: String, val side: String,
    val type: String, val limitPriceRaw: Long?, val qtyRaw: Long, val filledQtyRaw: Long, val avgFillPriceRaw: Long?,
    val status: String, val rejectReason: String?, val attempts: Int, val lastSeq: Long, val createdAtMs: Long, val updatedAtMs: Long)

@Entity(tableName = "outbox")
data class OutboxEntity(@PrimaryKey val clientOrderId: String, val requestJson: String, val attempts: Int,
    val nextAttemptAtMs: Long, val lastError: String?, val createdAtMs: Long)

@Entity(tableName = "favorites") data class FavoriteEntity(@PrimaryKey val symbol: String, val position: Int)
```
Ship exported schemas and a migration test.

### 7.2 MarketRepository
- `fun tickers(symbols: List<Symbol>): Flow<ImmutableMap<Symbol, TickerUi-ready Ticker>>` seeds from `/ticker/24hr`, then applies `@miniTicker` events. Updates are aggregated on `@DefaultDispatcher` and emitted at most every **100 ms**.
- `fun klines(symbol, interval): Flow<List<Kline>>` loads from REST, then extends the last candle from the trade stream.
- `fun trades(symbol): Flow<ImmutableList<Trade>>` is a ring buffer of the last 50.
- `val connection: StateFlow<ConnectionState>`

### 7.3 OrderBookRepository
`fun book(symbol: Symbol, depth: Int = 7): Flow<OrderBookUi>` uses `OrderBookSyncer`, emits a top-N snapshot `sample(100ms)`, and exposes `resyncCount`.

### 7.4 OrderRepository and the outbox

```mermaid
sequenceDiagram
  participant UI as Order ticket
  participant UC as PlaceOrderUseCase
  participant DB as Room (orders + outbox)
  participant WM as OrderSendWorker
  participant S as Mock server
  UI->>UC: confirm (after BiometricPrompt)
  UC->>DB: TX: insert Order(QUEUED) + Outbox(key=UUID)
  UC->>WM: enqueueUniqueWork("outbox", KEEP, network constraint, expedited)
  WM->>DB: mark SENDING
  WM->>S: POST /v1/orders  Idempotency-Key: UUID
  alt 2xx (or replayed)
    S-->>WM: OrderDto
    WM->>DB: TX: apply Accepted/Fill, delete outbox row
  else 4xx business (422)
    WM->>DB: TX: REJECTED, delete outbox row
  else IO error / timeout / 5xx / no response
    WM->>DB: back to QUEUED, attempts+1 (same key)
    WM-->>WM: Result.retry() (exponential backoff)
  end
```

Rules:
- `PlaceOrderUseCase` validates (qty > 0, limit price for LIMIT, balance estimate) and writes **in one transaction** before any network call.
- `OrderSendWorker` is a `CoroutineWorker` with a Hilt-injected `WorkerFactory`. It drains the outbox oldest-first, with a network constraint and exponential backoff. It must survive process death; prove that with an instrumented test.
- **The key is never regenerated.** A retry after "unknown outcome" (the request may have committed) is safe *only* because the key is reused.
- **Reconciliation** runs on app start, on order-socket reconnect and after the worker finishes. It calls `GET /v1/orders` plus `GET /v1/orders/{id}` for every local SENDING order, then applies `ServerSnapshot` events (the server wins). A SENDING order the server doesn't know returns to QUEUED.
- Cancel: QUEUED → local cancel (delete the outbox row). OPEN or PARTIALLY_FILLED → `DELETE` then CANCEL_REQUESTED, and wait for the update.

---

## 8. Low-level design: features (UI layer)

Each feature has `XxxRoute` (wires the ViewModel), a stateless `XxxScreen(state, onAction)`, a `XxxViewModel` exposing `StateFlow<XxxUiState>` built with `stateIn(viewModelScope, WhileSubscribed(5_000), initial)`, and `XxxAction` (a sealed interface for user intents). UI models are `@Immutable` and use `ImmutableList`.

### 8.1 Watchlist
```kotlin
data class WatchlistUiState(val portfolio: PortfolioSummaryUi?, val filter: Filter, val rows: ImmutableList<WatchRowUi>,
                            val connection: ConnectionUi)      // Live(latencyMs) | Reconnecting(attempt, secondsLeft, progress) | Offline
data class WatchRowUi(val symbol: String, val base: String, val name: String, val price: String, val changeText: String,
                      val direction: Direction, val sparkline: ImmutableList<Float>, val flash: Flash, val flashKey: Long)
```
- Flash: the ViewModel compares each new price with the previous one and sets `flash = Up/Down` plus a new `flashKey`. The row animates a background gradient for about 600 ms. **Read the animated value inside `drawBehind`** so the flash does not recompose the row.
- `LazyColumn` with stable `key = symbol` and `contentType`.
- While reconnecting: rows at 45% alpha and desaturated, no flashes, banner countdown driven by `ConnectionState.Reconnecting.retryAtMs`.

### 8.2 Symbol detail
State holds the price header, chart points (normalized floats), selected timeframe, tab, order book UI (bids/asks with depth fractions 0..1, spread, buy/sell ratio), trades and the user's open orders for this symbol. The chart is a Compose `Canvas`: a smoothed cubic path, a gradient fill, a glow (a wide stroke at low alpha under the main stroke), a dashed last-price line and a pulsing end dot.

### 8.3 Order ticket (ModalBottomSheet)
Fields: side, type, limit price (stepper ± tick size), amount (text + slider snapping to 0/25/50/75/100% of available), and a derived total/fee. Validation errors appear inline. Confirm opens **BiometricPrompt** (`BIOMETRIC_STRONG or DEVICE_CREDENTIAL`; check `BiometricManager.canAuthenticate` and handle API 28–29, where that combination isn't supported), then `PlaceOrderUseCase`, then dismisses the sheet, navigates to Orders and shows the "Order placed" snackbar. The client order ID is generated when the sheet opens and shown truncated with a copy button.

### 8.4 Orders
Summary tiles, filter chips, Active (QUEUED, SENDING, OPEN, PARTIALLY_FILLED, CANCEL_REQUESTED) and Today (terminal). QUEUED cards show the offline note, including the retry count. A partial fill shows a progress bar.

### 8.5 Navigation
Type-safe routes: `Watchlist`, `SymbolDetail(symbol: String)`, `OrderTicket(symbol: String, side: String)` (bottom sheet destination), `Orders`, `Portfolio`. The floating nav bar is shown on top-level destinations only. Deep link `tickflow://symbol/{symbol}`.

---

## 9. Design system (core:designsystem): match the HTML

**Colors (dark only):** bg `#08090B`; surface1 `#111318`; surface2 `#171A21`; surface3 `#1F232C`; outline `#FFFFFF` @ 7%; text1 `#F4F5F7`; text2 `#9BA1AE`; text3 `#6B7280`; up `#2FE6A0` (bg @ 12%); down `#FF5D73` (bg @ 12%); warn `#F5B544` (bg @ 12%); accent gradient `#8B5CF6 → #3B82F6`.
Buy button gradient `#4BF2B0 → #14C989` with text `#04130C`. Sell button gradient `#FF7A8C → #E5394F` with white text.

**Type:** Inter (bundle it in `res/font`). Every number uses `fontFeatureSettings = "tnum"` (tabular figures). Scale: hero price 42/48 SemiBold (−1.6 tracking); screen title 30 Bold; section title 22 Bold; body 15–16; caption 12–13; overline 11.5 SemiBold uppercase with +0.08em tracking.

**Shape:** cards 18–26 dp radius; pills fully rounded; buttons 56 dp tall, fully rounded; bottom sheet top radius 30 dp. 1 dp hairline borders at 7–9% white.

**Components to build (with `@Preview`s):** `TickFlowTheme`, `PriceText` (tabular, optional decimals dimmed), `ChangePill`, `CoinAvatar` (gradient circle + letter), `Sparkline`, `PriceChart`, `OrderBookRow` (depth bar via `drawBehind`), `RatioBar`, `StatusChip` (Queued / Open / Partially filled / Filled / Cancelled / Rejected), `ConnectionPill`, `ReconnectingBanner` (countdown bar), `FilterChipRow`, `SegmentedToggle`, `AmountSlider` (ticks + snapping), `GradientButton`, `FloatingNavBar` (translucent surface, badge), `SummaryTile`, `OrderCard`, `HistoryRow`.

**Motion:** price flash 600 ms; number change uses `AnimatedContent` slide-up only on the hero price; sheet uses the default M3 motion; respect the system "remove animations" setting.

**Accessibility:** content descriptions on icon buttons and avatars. Price changes are announced politely at most every 5 s for the focused symbol, never on every tick. Minimum touch target 48 dp. Text scales to 200% without clipping (test it).

---

## 10. Observability (debug builds)

A **Diagnostics sheet**, opened by long-pressing the Live pill, shows:
- messages/sec (1 s and 60 s)
- parse time p50/p95 (rolling reservoir)
- current subscriptions
- reconnect count and the last reason
- order-book resync count
- outbox size
- the last 20 order events

This is what the README GIF will show.

---

## 11. Mock exchange server (mockserver/)

- Ktor 3 on Netty, port 8080, kotlinx.serialization, structured logs. Run with `./gradlew :mockserver:run`.
- **State:** in-memory and guarded by a `Mutex`; it resets on restart. Account starts with 12,450.32 USDT and some base balances.
- **Idempotency store:** `key → (requestHash, statusCode, responseBody, createdAt)` with a 24 h TTL.
  - Same key + same body: replay the stored response with header `Idempotent-Replayed: true`.
  - Same key + different body: `422 IDEMPOTENCY_KEY_REUSED`.
  - Same key while the first request is still in flight: `409 REQUEST_IN_PROGRESS` (the client retries later).
  - A missing key: `400`.
- **Validation:** insufficient balance returns `422 INSUFFICIENT_BALANCE`. Bad qty or price returns `400`.
- **Matching:** the server subscribes to the Binance `@trade` stream for active symbols, falling back to a random-walk price simulator if offline.
  - MARKET orders fill at once, in 1–3 partial fills over about 1 s.
  - LIMIT BUY fills when last ≤ limit; LIMIT SELL fills when last ≥ limit.
  - Partial fills come in 2–3 chunks.
- **Order updates:** a WebSocket at `/v1/order-updates` broadcasts every change, with a per-order `seq`.
- **Chaos** via `POST /admin/chaos` (also settable from env vars): `failRate` (500s), `delayMs` (random latency), `dropAfterCommitRate` (commit the order, then close the connection without responding, which is the duplicate-maker), `wsDropRate`. `GET /admin/stats` reports requests, replays and orders.
- **Tests:** idempotency (replay, conflict, in-flight), matching rules, chaos does not create duplicates.

---

## 12. Phases, deliverables and acceptance criteria

Work strictly phase by phase. At the end of each phase:
1. run `./gradlew build` and all tests for the phase
2. update `docs/PROGRESS.md` (done, decisions, measured numbers, known issues)
3. commit
4. **stop and summarise for review**

### Phase 0: Bootstrap
Gradle setup, version catalog, convention plugins, all modules empty but wired, Hilt app, Compose theme skeleton, ktlint/detekt, GitHub Actions (build + lint + unit tests), `docs/` with ADR stubs, `PROGRESS.md`.
**Done when:** CI is green on a skeleton app that launches to an empty Watchlist screen.

### Phase 1: Live prices (Watchlist)
`Fixed`, `Backoff`, `TokenBucket`, `OkHttpMarketSocket`, `SubscriptionManager`, `NetworkMonitor`, `MarketRepository.tickers`, Watchlist UI with real data, flashes, Live/latency pill, reconnecting state and banner, process-lifecycle start/stop, Diagnostics sheet (v1).
**Tests:** Fixed parse/format; backoff schedule with virtual time; token bucket; MockWebServer WebSocket: drop → reconnect → resubscribe; serverShutdown → reconnect; ViewModel flash logic with Turbine.
**Done when:** airplane mode on → banner with countdown; off → live within 2 s; the 20 symbols tick smoothly.

### Phase 2: Symbol detail and order book
`LocalOrderBook`, `OrderBookSyncer` (exact procedure, gap → resync), klines, trades ring buffer, chart Canvas, timeframes, tabs, two-column book with depth, ratio bar. Compose performance pass: stable models, `drawBehind` reads, recomposition counts checked in Layout Inspector. JankStats before and after.
**Tests:** order book apply, stale, gap, zero-qty; syncer with a scripted event sequence that includes a gap; chart point normalization.
**Done when:** the book never drifts (cross-check against a fresh REST snapshot periodically in debug and log any mismatch), and jank numbers are recorded in PROGRESS.md.

### Phase 3: Orders (correctness under failure)
Mock server complete (section 11). Room schema, `OrderStateMachine`, `PlaceOrderUseCase`, outbox + `OrderSendWorker`, `OrderUpdatesSocket`, reconciliation, cancel flows, ticket sheet with BiometricPrompt, Orders screen, snackbar, nav badge.
**Tests:** every state-machine cell; worker outcomes (2xx, 422, 5xx, IO, replay); **chaos test: 100 iterations with `dropAfterCommitRate=1.0` for the first attempt → exactly one server order per key**; outbox survives process death (instrumented); DAO and migration tests; server tests.
**Done when:** placing an order in airplane mode shows QUEUED with the offline note, and it lands exactly once when the network returns.

### Phase 4: Proof and polish
`benchmark` module: `StartupTimingMetric` (cold) and `FrameTimingMetric` (watchlist scroll under `FakeMarketSocket` at 50 msg/s); Baseline Profile generation, with cold start measured before and after. Compose UI tests (ticket validation, banner states, order status chips). CI adds instrumented tests on an emulator and uploads reports. LeakCanary and StrictMode clean. Accessibility pass (TalkBack, 200% font). README: pitch, architecture diagram, design decisions (link the ADRs), **metrics table with real numbers**, a 30-second GIF (airplane-mode reconnect, live order book, an order going QUEUED → OPEN → FILLED), and how to run the app and server. Tag `v1.0.0`.

---

## 13. Working rules

- Start each phase with a written plan: list the files you will create or change and the tests you will write, then wait for approval.
- **Never** add a dependency not listed in section 3 without asking. Never add an API key or secret anywhere.
- Keep `core:model` and `core:common` free of Android imports. Never use `Double`/`Float` for prices or quantities in domain code (UI chart coordinates may be floats).
- No `GlobalScope`, no `runBlocking` in app code, no work on the main thread beyond UI. Inject dispatchers.
- Write tests alongside the code, not afterwards. Don't weaken or delete a failing test to make it pass; fix the cause or ask.
- Don't claim a metric you haven't measured. Put measured numbers in PROGRESS.md with the device model and the build type.
- Small, focused commits (`feat(watchlist): …`, `test(order): …`, `perf(ui): …`).
- When the HTML design and Material defaults disagree, the HTML wins. When the design is silent, follow Material 3.
- If you find this spec wrong (for example, an upstream API behaves differently), stop, explain what you found, and propose a fix.
