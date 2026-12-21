import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import org.jetbrains.kotlin.gradle.dsl.JvmDefaultMode

plugins {
    id("org.jetbrains.intellij.platform.module")
    alias(libs.plugins.kotlin)
}

kotlin {
    jvmToolchain(25)
    compilerOptions { jvmDefault = JvmDefaultMode.NO_COMPATIBILITY }
}

dependencies {
    implementation(project(":core"))

    intellijPlatform {
        create(IntelliJPlatformType.IntellijIdea, providers.gradleProperty("platformVersion")) {
            useInstaller = false
        }
        bundledPlugin("org.jetbrains.idea.maven")
    }
}
