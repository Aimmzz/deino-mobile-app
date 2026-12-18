rootProject.name = "deino"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

// Aplikasi
include(":androidApp")
include(":composeApp")

// Core
include(":core:common")
include(":core:designsystem")
include(":core:network")
include(":core:database")
include(":core:datastore")
include(":core:platform")
include(":core:quran")
include(":core:prayer")
include(":core:target")
include(":core:doa")

// Fitur
include(":feature:home")
include(":feature:quran")
include(":feature:prayer")
include(":feature:target")
include(":feature:profile")
include(":feature:doa")
include(":feature:qibla")
include(":feature:fasting")
include(":feature:learn")
include(":feature:onboarding")
