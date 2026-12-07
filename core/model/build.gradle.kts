plugins {
    alias(libs.plugins.tickflow.jvm.library)
}

// Pure Kotlin: domain types, fixed-point math, order state machine, order book.
// Adding an Android dependency here is a build-breaking mistake by design.
