pluginManagement {
    repositories {
        // Explicit Google Maven endpoint as fallback
        maven(url = uri("https://maven.google.com"))
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
        maven(url = uri("https://jitpack.io"))
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // Explicit Google Maven endpoint as fallback
        maven(url = uri("https://maven.google.com"))
        google()
        mavenCentral()
        maven(url = uri("https://jitpack.io"))
    }
}

rootProject.name = "Veggie express"
include(":app")
