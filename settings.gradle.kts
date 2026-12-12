pluginManagement {
    includeBuild("build-logic")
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

rootProject.name = "readEbooks"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":app")
include(":benchmark")

include(":core:model")
include(":core:common")
include(":core:database")
include(":core:datastore")
include(":core:designsystem")
include(":core:testing")

include(":domain")

include(":data:library")
include(":data:annotation")
include(":data:backup")

include(":engine:api")
include(":engine:epub")
include(":engine:pdf")
include(":engine:djvu")
include(":engine:convert")

include(":feature:library")
include(":feature:reader")
include(":feature:annotations")
include(":feature:tts")
include(":feature:settings")
