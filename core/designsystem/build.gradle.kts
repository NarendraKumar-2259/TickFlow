plugins {
    alias(libs.plugins.tickflow.android.library)
    alias(libs.plugins.tickflow.android.compose)
}

// Theme, tokens and reusable components. Compose material3 is exposed as api so every
// screen uses the same components and theme.
dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.ui.tooling.preview)
}
