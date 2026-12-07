plugins {
    alias(libs.plugins.tickflow.android.library)
    alias(libs.plugins.tickflow.android.hilt)
}

// Binance market-data socket, REST clients, mock-server orders API.
dependencies {
    implementation(projects.core.model)
    implementation(projects.core.common)
}
