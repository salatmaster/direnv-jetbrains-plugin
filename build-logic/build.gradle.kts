plugins {
    `kotlin-dsl`
}

// Compile-only: the root build loads these plugins once for every module (the Kotlin Gradle
// plugin breaks when each subproject loads its own copy).
dependencies {
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.detekt.gradle.plugin)
}
