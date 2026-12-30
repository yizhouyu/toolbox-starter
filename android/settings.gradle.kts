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

// :app is the shell (home, settings, updates). :core is what every tool shares.
// Each tool is one feature-* module that sees only :core, never another tool or :app.
include(":app", ":core")
include(":feature-counter")
// New tool: add include(":feature-<name>") here (see AGENTS.md, "Add a tool")
