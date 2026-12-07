plugins {
    alias(libs.plugins.tickflow.android.library)
    alias(libs.plugins.tickflow.android.hilt)
}

// Repositories and background work. The only layer features talk to.
dependencies {
    api(projects.core.model)
    implementation(projects.core.common)
    implementation(projects.core.network)
    implementation(projects.core.database)
}
