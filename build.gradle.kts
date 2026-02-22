import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("plugin.compose")
    id("org.jetbrains.compose")
    id("com.android.application")
}

extra["versionInt"] = 1
extra["versionString"] = (extra["versionInt"] as Int).toString(16).padStart(6, '0').chunked(2).joinToString(".").replace(Regex("0([0-9])"), "$1")

group = "com.martmists.nothingaichanger"
version = extra["versionString"] as String


repositories {
    mavenCentral()
    google()
    maven("https://api.xposed.info/")
    maven("https://jitpack.io")
}

dependencies {
    compileOnly("de.robv.android.xposed:api:${Versions.xposed}")

    implementation("androidx.compose.material3:material3:${Versions.material3}")
    implementation("androidx.compose.foundation:foundation:${Versions.foundation}")
    implementation("androidx.compose.material:material-icons-extended:${Versions.materialIcons}")
    implementation("androidx.activity:activity-compose:${Versions.activityCompose}")
}

tasks {
    withType<JavaCompile> {
        sourceCompatibility = Versions.jvmTarget.toString()
        targetCompatibility = Versions.jvmTarget.toString()
    }

    withType<KotlinCompile> {
        compilerOptions {
            jvmTarget = Versions.kotlinJvmTarget
        }
    }
}

android {
    compileSdk = Versions.androidTarget
    namespace = group.toString()

    defaultConfig {
        applicationId = group.toString()
        minSdk = 23
        versionCode = rootProject.extra["versionInt"] as Int
        versionName = rootProject.extra["versionString"] as String
    }

    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("KEYSTORE_FILE") ?: "keystore.jks")
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = System.getenv("KEY_ALIAS")
            keyPassword = System.getenv("KEY_PASSWORD")
        }
    }

    compileOptions {
        sourceCompatibility = Versions.jvmTarget
        targetCompatibility = Versions.jvmTarget
    }

    composeOptions {
        kotlinCompilerExtensionVersion = Versions.compose
    }
}