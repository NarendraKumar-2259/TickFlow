plugins {
    alias(libs.plugins.tickflow.android.library)
}

// Shared test fakes, fixtures and rules. Only ever a test dependency.
dependencies {
    api(projects.core.model)
    api(projects.core.common)
    api(libs.junit4)
    api(libs.kotlinx.coroutines.test)
}
