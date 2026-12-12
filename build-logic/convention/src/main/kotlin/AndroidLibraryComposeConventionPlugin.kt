import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import ze.ebooks.reader.zddt3.buildlogic.lib
import ze.ebooks.reader.zddt3.buildlogic.libs
import ze.ebooks.reader.zddt3.buildlogic.pluginId

class AndroidLibraryComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("readebooks.android.library")
        pluginManager.apply(libs.pluginId("kotlin-compose"))

        extensions.configure<LibraryExtension> {
            buildFeatures.compose = true
        }
        dependencies {
            val bom = platform(libs.lib("androidx-compose-bom"))
            // api: modules exposing Compose types (engine:api, designsystem) pass the BOM to consumers.
            add("api", bom)
            add("androidTestImplementation", bom)
            add("implementation", libs.lib("androidx-compose-ui-tooling-preview"))
            add("debugImplementation", libs.lib("androidx-compose-ui-tooling"))
        }
    }
}
