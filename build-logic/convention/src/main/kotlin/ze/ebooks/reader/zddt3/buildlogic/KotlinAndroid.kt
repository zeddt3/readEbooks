package ze.ebooks.reader.zddt3.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

/** Shared Android config. AGP 9 compiles Kotlin itself (built-in Kotlin), no kotlin-android plugin. */
internal fun Project.configureKotlinAndroid(extension: CommonExtension) {
    extension.apply {
        compileSdk = ProjectConfig.COMPILE_SDK
        compileSdkMinor = ProjectConfig.COMPILE_SDK_MINOR
        defaultConfig.minSdk = ProjectConfig.MIN_SDK
        compileOptions.sourceCompatibility = ProjectConfig.JAVA_VERSION
        compileOptions.targetCompatibility = ProjectConfig.JAVA_VERSION
        testOptions.unitTests.isReturnDefaultValues = true
    }
    configureKotlin()
    configureJUnit5()
}

internal fun Project.configureKotlin() {
    tasks.withType<KotlinJvmCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            allWarningsAsErrors.set(false)
        }
    }
}

/** JUnit 5 (Jupiter) for local tests; vintage engine keeps JUnit 4 / Robolectric tests running. */
internal fun Project.configureJUnit5() {
    dependencies {
        add("testImplementation", platform(libs.lib("junit5-bom")))
        add("testImplementation", libs.lib("junit5-jupiter"))
        add("testRuntimeOnly", libs.lib("junit5-platform-launcher"))
        add("testRuntimeOnly", libs.lib("junit5-vintage-engine"))
        add("testImplementation", libs.lib("kotlinx-coroutines-test"))
    }
    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }
}
