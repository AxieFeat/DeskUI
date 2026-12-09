@file:Suppress("UnstableApiUsage")

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "deskui"

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.PREFER_SETTINGS

    repositories {
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
    }
}

pluginManagement {
    includeBuild("build-logic")

    repositories {
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        gradlePluginPortal()
    }
}

project("core")
project("controls")
project("layout")
project("data")
project("charts")
project("theme-kids")
project("all")
project("demo")

/**
 * Includes a subproject prefixed with `${rootProject.name}-`.
 */
fun project(moduleName: String): String {
    return "${rootProject.name}-$moduleName".also { name -> include(name) }
}
