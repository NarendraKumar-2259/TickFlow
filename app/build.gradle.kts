plugins {
    alias(libs.plugins.tickflow.android.application)
    alias(libs.plugins.tickflow.android.compose)
    alias(libs.plugins.tickflow.android.hilt)
    alias(libs.plugins.kotlin.serialization)
}

val mockServerUrl: String = providers.gradleProperty("tickflow.mockServerUrl").get()

android {
    namespace = "com.tickflow.app"

    defaultConfig {
        applicationId = "com.tickflow.app"
        versionCode = 1
        versionName = "0.1.0"

        buildConfigField("String", "MOCK_SERVER_URL", "\"$mockServerUrl\"")
        // When true, market data and orders come from in-process fakes (deterministic, offline).
        buildConfigField("boolean", "USE_FAKE_DATA", "false")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        // Release-like build for Macrobenchmark and Baseline Profile generation: minified and
        // not debuggable (so timings are realistic), signed with the debug key so it installs,
        // and fed by fakes so every run sees the same tick rate.
        create("benchmark") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
            isDebuggable = false
            buildConfigField("boolean", "USE_FAKE_DATA", "true")
        }
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(projects.core.data)
    implementation(projects.feature.watchlist)
    implementation(projects.feature.symbol)
    implementation(projects.feature.order)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.profileinstaller)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit4)
}
