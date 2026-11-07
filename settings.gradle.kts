rootProject.name = "snowball-damage"

pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://repo.papermc.io/repository/maven-public/")
    }
}

plugins {
    // Auto-provision the Java 25 toolchain if it is not installed locally.
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.10.0"
}
