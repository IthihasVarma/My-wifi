pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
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

rootProject.name = "MyWifi"
include(":app")

// Core Modules
include(":core:designsystem")
include(":core:network")
include(":core:database")
include(":core:wifi")
include(":core:common")

// Feature Modules
include(":feature:scanner")
include(":feature:speedtest")
include(":feature:troubleshooting")
include(":feature:report")
