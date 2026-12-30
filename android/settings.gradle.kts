pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "Toolbox"

// Where is the Android SDK? If neither ANDROID_HOME nor local.properties says, use the folder Android Studio installs
// it to, and write it into local.properties (not in git), as Android Studio does when it opens the project.
// So ./gradlew and the scripts work without opening the project in Android Studio first.
run {
    val props = file("local.properties")
    val known = System.getenv("ANDROID_HOME") != null || System.getenv("ANDROID_SDK_ROOT") != null ||
        (props.exists() && props.readText().contains("sdk.dir"))
    if (!known) {
        val windows = System.getProperty("os.name").startsWith("Windows")
        val home = System.getenv("HOME")?.takeUnless { windows } ?: System.getProperty("user.home")
        val sdk = listOfNotNull(
            System.getenv("LOCALAPPDATA")?.takeIf { windows }?.let { "$it\\Android\\Sdk" },   // Windows
            "$home/Library/Android/sdk",                                                       // macOS
            "$home/Android/Sdk",                                                               // Linux
        ).map(::File).firstOrNull { it.isDirectory }
        if (sdk != null) props.appendText("sdk.dir=" + sdk.path.replace("\\", "\\\\").replace(":", "\\:") + "\n")
    }
}

// :app is the shell (home, settings, updates). :core is what every tool shares.
// Each tool is one feature-* module that sees only :core, never another tool or :app.
include(":app", ":core")
include(":feature-counter")
// New tool: add include(":feature-<name>") here (see AGENTS.md, "Add a tool")
