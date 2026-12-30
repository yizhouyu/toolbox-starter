// What every tool shares: the Tool interface, colours and text sizes, small UI pieces.
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.toolbox.core"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }
    defaultConfig {
        minSdk = 26
    }
    buildFeatures {
        compose = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // api: every tool builds its screens with these
    val composeBom = platform("androidx.compose:compose-bom:2026.12.00")
    api(composeBom)
    api("androidx.compose.ui:ui")
    api("androidx.compose.material3:material3")
    api("androidx.compose.material:material-icons-core:1.7.8")
    api("androidx.activity:activity-compose:1.13.0")
    api("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
}
