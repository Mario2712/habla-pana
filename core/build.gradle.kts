import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    api(libs.kotlinx.serialization.json)
    testImplementation(libs.junit)
}

tasks.test {
    // Die Inhaltsdateien der App werden mitgetestet.
    val contentDir = (findProperty("contentDir") as String?)
        ?: rootProject.file("app/src/main/assets/lessons").absolutePath
    systemProperty("contentDir", contentDir)
    testLogging {
        events("failed")
        exceptionFormat = TestExceptionFormat.FULL
    }
}
