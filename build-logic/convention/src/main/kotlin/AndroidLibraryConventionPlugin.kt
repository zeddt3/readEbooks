import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import ze.ebooks.reader.zddt3.buildlogic.ProjectConfig
import ze.ebooks.reader.zddt3.buildlogic.configureKotlinAndroid
import ze.ebooks.reader.zddt3.buildlogic.defaultNamespace
import ze.ebooks.reader.zddt3.buildlogic.libs
import ze.ebooks.reader.zddt3.buildlogic.pluginId

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("android-library"))

        extensions.configure<LibraryExtension> {
            namespace = defaultNamespace()
            configureKotlinAndroid(this)
            defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            testOptions.targetSdk = ProjectConfig.TARGET_SDK
            lint.targetSdk = ProjectConfig.TARGET_SDK
        }
    }
}
