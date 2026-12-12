import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import ze.ebooks.reader.zddt3.buildlogic.ProjectConfig
import ze.ebooks.reader.zddt3.buildlogic.configureKotlinAndroid
import ze.ebooks.reader.zddt3.buildlogic.lib
import ze.ebooks.reader.zddt3.buildlogic.libs
import ze.ebooks.reader.zddt3.buildlogic.pluginId

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("android-application"))
        pluginManager.apply(libs.pluginId("kotlin-compose"))

        extensions.configure<ApplicationExtension> {
            configureKotlinAndroid(this)
            defaultConfig.targetSdk = ProjectConfig.TARGET_SDK
            defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            buildFeatures.compose = true
        }
        dependencies {
            add("implementation", platform(libs.lib("androidx-compose-bom")))
            add("androidTestImplementation", platform(libs.lib("androidx-compose-bom")))
        }
    }
}
