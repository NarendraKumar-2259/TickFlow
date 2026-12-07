plugins {
    alias(libs.plugins.tickflow.android.library)
    alias(libs.plugins.tickflow.android.hilt)
}

// Room database: orders, outbox, favorites.
dependencies {
    implementation(projects.core.model)
}
