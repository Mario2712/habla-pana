import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val appVersionName = (findProperty("versionName") as String?) ?: "0.1.0-lokal"
val appVersionCode = (findProperty("versionCode") as String?)?.toInt() ?: 1

android {
    namespace = "app.hablapana"
    compileSdk = 36

    defaultConfig {
        applicationId = "app.hablapana"
        minSdk = 29
        targetSdk = 36
        versionCode = appVersionCode
        versionName = appVersionName
    }

    // Fester Signaturschlüssel, damit jede neue APK über die alte installiert werden kann.
    // Er liegt nicht im Repository: GitHub Actions legt ihn aus den Secrets SIGNING_KEYSTORE
    // und SIGNING_PASSWORD an. Fehlt er, wird mit dem Testschlüssel signiert.
    // Debug-Builds: eigener, öffentlicher Testschlüssel (Standardpasswort "android"), damit
    // jede Debug-APK über die vorige installiert werden kann. Nur für die Debug-App gedacht.
    signingConfigs.getByName("debug") {
        storeFile = file("debug.keystore")
        storePassword = "android"
        keyAlias = "androiddebugkey"
        keyPassword = "android"
    }

    val keystore = rootProject.file("keystore/habla-pana.jks")
    val signingPassword = System.getenv("SIGNING_PASSWORD")
    if (keystore.exists() && !signingPassword.isNullOrEmpty()) {
        signingConfigs.create("shared") {
            storeFile = keystore
            storePassword = signingPassword
            keyAlias = "hablapana"
            keyPassword = signingPassword
        }
    }

    buildTypes {
        release {
            // R8: entfernt ungenutzten Code, optimiert und verkleinert die App spürbar
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("shared") ?: signingConfigs.getByName("debug")
            resValue("string", "app_name", "Habla Pana")
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            resValue("string", "app_name", "Habla Pana Debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    implementation(project(":core"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.icons.core)
    // Installiert das Baseline-Profil auch bei APKs, die nicht über den Play Store kommen
    implementation(libs.androidx.profileinstaller)
}
