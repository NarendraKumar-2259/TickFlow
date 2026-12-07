# Progress

Updated at the end of every phase (see `docs/SPEC.md` section 12).

| Phase | Status |
|---|---|
| 0. Bootstrap | Done |
| 1. Live prices (Watchlist) | Not started |
| 2. Symbol detail and order book | Not started |
| 3. Orders (correctness under failure) | Not started |
| 4. Proof and polish | Not started |

---

## Phase 0: Bootstrap

### Done

- Gradle 9.9.3 wrapper; the daemon runs on JDK 21 (`gradle/gradle-daemon-jvm.properties`),
  bytecode targets Java 17.
- Version catalog `gradle/libs.versions.toml`. Every version was checked against Google Maven,
  Maven Central and the Gradle Plugin Portal on 2026-12-07 and is the latest stable release.
- Convention plugins in `build-logic/convention`: `tickflow.android.application`,
  `.library`, `.feature`, `.compose`, `.hilt`, `tickflow.jvm.library`.
- All modules from SPEC section 4 exist and are wired with the dependency rules:
  features see only `core:data`, `core:designsystem`, `core:model`.
- Hilt application, single activity, edge to edge, type-safe Navigation Compose with the
  Watchlist as start destination.
- Build types `debug`, `release` (minified) and `benchmark` (release-like, debug-signed,
  `USE_FAKE_DATA = true`). `MOCK_SERVER_URL` comes from the `tickflow.mockServerUrl` Gradle property.
- Network security config: HTTPS only, except cleartext to `10.0.2.2` in debug.
- `TickFlowTheme` with the dark palette, type scale (tabular figures for numbers) and shapes
  from SPEC section 9.
- Mock server skeleton: Ktor on Netty, `GET /health`.
- ktlint (official style) and detekt on every module; GitHub Actions workflow.
- ADR-001 to ADR-006.

### Tests

- `core:model`, `core:common`: `ModulePurityTest` fails if Android ever lands on the classpath.
- `feature:watchlist`: `WatchlistViewModelTest` (Turbine) checks Loading, then Empty.
- `mockserver`: `HealthRouteTest` with Ktor `testApplication`.

### Decisions

- **Spec deviation: compileSdk 37.1, targetSdk 36.** The latest stable AndroidX releases
  (Compose BOM 2026.12.00, core 1.19.1, lifecycle 2.11.1, navigation 2.10.2, hilt 1.4.0)
  refuse to build against compileSdk 36 (Compose 1.13 needs the 37.1 minor release).
  compileSdk only sets the API surface the code compiles against; targetSdk, which controls
  runtime behaviour, stays at 36 as specified. The alternative (pinning older libraries)
  would break the "latest stable" rule.
- **Kotlin 2.4.21, not 2.5.0.** Hilt 2.61, the latest release, embeds a Kotlin metadata
  reader that stops at 2.4 and fails on classes compiled by 2.5. Move to 2.5 once Hilt
  supports it.
- **Detekt 1.23.8, not 2.0.** Detekt 2.0 is still alpha, and the spec asks for stable versions.
- **Inter is not bundled yet.** The type scale uses the platform sans-serif until the font is
  added in Phase 1, so only the family changes later.
- **Explicit API mode** is on for every `core:*` module (compiler flag set by the conventions).
- **JUnit 5 on the JVM, JUnit 4 on Android.** Pure Kotlin modules and the server use JUnit 5;
  Android modules use JUnit 4 because Robolectric and Compose UI tests need it.

### Measured numbers

None yet. Phase 0 has no runtime behaviour to measure.

### Verified

- `./gradlew build` (compile, Android lint, unit tests, ktlint, detekt) passes locally:
  4 tests, 0 failures.
- The debug build installs and launches to the empty Watchlist screen on the `Medium_Phone`
  emulator (API 37, 16 KB page-size system image), with no crash.

### Known issues

- `docs/design/TickFlow_Screens.html` is not in the repository yet; it is needed from Phase 1.
- CI has not run yet: the repository has no GitHub remote.
- On the development machine Java cannot reach the internet over IPv6, so Gradle is run
  with `-Djava.net.preferIPv4Stack=true`. This is a local network quirk, not a project setting.
