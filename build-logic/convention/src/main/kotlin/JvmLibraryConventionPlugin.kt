import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure
import ze.ebooks.reader.zddt3.buildlogic.ProjectConfig
import ze.ebooks.reader.zddt3.buildlogic.configureJUnit5
import ze.ebooks.reader.zddt3.buildlogic.configureKotlin
import ze.ebooks.reader.zddt3.buildlogic.libs
import ze.ebooks.reader.zddt3.buildlogic.pluginId

/** Pure Kotlin/JVM modules (no Android dependency), e.g. :core:model. */
class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("kotlin-jvm"))
        extensions.configure<JavaPluginExtension> {
            sourceCompatibility = ProjectConfig.JAVA_VERSION
            targetCompatibility = ProjectConfig.JAVA_VERSION
        }
        configureKotlin()
        configureJUnit5()
        // Lets `./gradlew testDebugUnitTest` (CLAUDE.md) also run tests of JVM-only modules.
        tasks.register("testDebugUnitTest") {
            group = "verification"
            dependsOn("test")
        }
        Unit
    }
}
