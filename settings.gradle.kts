import org.jetbrains.intellij.platform.gradle.extensions.intellijPlatform

pluginManagement {
    includeBuild("build-logic")
}

plugins {
    // Lets Gradle provision the JVM 25 toolchain automatically, so a clean checkout builds
    // even when the contributor has a different JDK installed.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
    id("org.jetbrains.intellij.platform.settings") version "2.20.1"
    // Whole-program linter; adds kotachiCheck to every `check`.
    id("io.pfaulabs.kotachi") version "0.11.1"
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        intellijPlatform { defaultRepositories() }
    }
}

rootProject.name = "direnv"

// Project paths match directory paths, so ":products:terminal" is exactly where the code lives.
include(
    "core",
    "products:terminal",
    "products:gradle",
    "products:java",
    "products:javascript",
    "products:maven",
    "products:rust",
    "products:go",
)
