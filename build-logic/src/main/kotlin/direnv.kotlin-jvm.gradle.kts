import dev.detekt.gradle.extensions.FailOnSeverity
import org.jetbrains.kotlin.gradle.dsl.JvmDefaultMode

// Every module: Kotlin for Java 25, warnings as errors, detekt with type resolution.
plugins {
    id("org.jetbrains.kotlin.jvm")
    id("dev.detekt")
}

// IDEA 2026.3 targets Java 25. NO_COMPATIBILITY avoids generating synthetic DefaultImpls bridges
// in classes implementing platform interfaces that carry deprecated default methods.
kotlin {
    jvmToolchain(25)
    compilerOptions {
        jvmDefault = JvmDefaultMode.NO_COMPATIBILITY
        allWarningsAsErrors = true
        extraWarnings = true
        progressiveMode = true
        freeCompilerArgs.addAll(
            "-Xjsr305=strict",
            "-Xjspecify-annotations=strict",
            "-Xreturn-value-checker=full",
        )
    }
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(isolated.rootProject.projectDirectory.file("config/detekt/detekt.yml"))
    failOnSeverity = FailOnSeverity.Info
}

// The plain `detekt` task analyzes without types and would only repeat a subset of the other two.
tasks.named("detekt") { enabled = false }
tasks.named("check") { dependsOn("detektMain", "detektTest") }
