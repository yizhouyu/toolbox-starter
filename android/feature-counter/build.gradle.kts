// 计数器 / Counter: the example tool, and the template for new ones (AGENTS.md, "Add a tool").
// It sees only :core. Another tool or :app is not on its classpath, so using one does not compile.
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.toolbox.counter"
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
    implementation(project(":core"))

    testImplementation("junit:junit:4.13.2")
}
