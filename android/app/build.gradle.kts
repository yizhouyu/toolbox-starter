import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Your own signing key (README, step 3; scripts/make-key.sh): android/keystore.properties, not in git.
// Without it, both debug and release builds use the Android SDK's debug key from this computer.
val keystore = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "com.example.toolbox"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        // The app's identity on the phone. Change it once, before you rely on the app (README: "Rename it").
        // Changing it later installs a second, separate app; the first one keeps its data.
        applicationId = "com.example.toolbox"
        minSdk = 26
        targetSdk = 36
        // scripts/release.sh raises both; versionCode must go up with every release you install over the old one
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "UPDATE_URL", "\"${providers.gradleProperty("updateUrl").getOrElse("").trim()}\"")
    }

    signingConfigs {
        if (keystore.getProperty("storeFile") != null) {
            create("mine") {
                storeFile = file(keystore.getProperty("storeFile"))
                storePassword = keystore.getProperty("storePassword")
                keyAlias = keystore.getProperty("keyAlias")
                keyPassword = keystore.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        val key = signingConfigs.findByName("mine") ?: signingConfigs.getByName("debug")
        release { signingConfig = key }
        // the same key for debug builds, so a debug build installs over a release one and back
        debug { signingConfig = key }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation(project(":core"))
    // The tools. New tool: add implementation(project(":feature-<name>")) here.
    implementation(project(":feature-counter"))

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20261213")   // Android's org.json is only a stub in JVM tests
}
