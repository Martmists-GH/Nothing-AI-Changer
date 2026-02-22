import org.gradle.api.JavaVersion
import org.jetbrains.compose.ComposeBuildConfig
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

object Versions {
    // === Kotlin ===
    const val kotlin = "2.3.0"

    // XPosed
    const val xposed = "82"

    // === Android ===
    const val material3 = "1.4.0"
    const val foundation = "1.10.3"
    const val materialIcons = "1.7.0"
    const val activityCompose = "1.12.4"

    // === Compose ===
    const val compose = ComposeBuildConfig.composeVersion

    // === Logging ===
    const val logback = "1.5.27"
    const val slf4j = "1.7.36"

    // === Targets ===
    const val androidTarget = 36
    val jvmTarget = JavaVersion.VERSION_21
    val kotlinJvmTarget = JvmTarget.JVM_21
}
