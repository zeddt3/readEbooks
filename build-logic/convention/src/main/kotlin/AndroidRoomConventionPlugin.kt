import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import ze.ebooks.reader.zddt3.buildlogic.lib
import ze.ebooks.reader.zddt3.buildlogic.libs
import ze.ebooks.reader.zddt3.buildlogic.pluginId

/**
 * Room via KSP. The applying module sets `room { schemaDirectory("$projectDir/schemas") }`
 * (the Room Gradle plugin is not on the build-logic classpath, so it is configured in the module script).
 */
class AndroidRoomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("ksp"))
        pluginManager.apply(libs.pluginId("room"))
        dependencies {
            add("implementation", libs.lib("androidx-room-runtime"))
            add("implementation", libs.lib("androidx-room-ktx"))
            add("ksp", libs.lib("androidx-room-compiler"))
        }
    }
}
