plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
    mavenCentral()
    google()
}

val kotlinVersion = "2.3.0"

dependencies {
    implementation(kotlin("gradle-plugin", kotlinVersion))

    implementation("org.jetbrains.kotlin:compose-compiler-gradle-plugin:$kotlinVersion")
    implementation("org.jetbrains.compose:compose-gradle-plugin:1.10.1")

    implementation("com.android.tools.build:gradle:9.0.0")
}
