plugins {
    alias(libs.plugins.tickflow.jvm.library)
}

// Pure Kotlin utilities: dispatchers, clock, errors, backoff, rate limiting.
dependencies {
    api(libs.kotlinx.coroutines.core)
}
