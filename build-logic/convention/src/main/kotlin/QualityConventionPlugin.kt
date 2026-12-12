import com.diffplug.gradle.spotless.SpotlessExtension
import io.gitlab.arturbosch.detekt.Detekt
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.named
import ze.ebooks.reader.zddt3.buildlogic.libs
import ze.ebooks.reader.zddt3.buildlogic.pluginId

/**
 * Repository-wide code quality, applied once to the root project (`./gradlew spotlessCheck detekt`).
 *
 * A single root-level spotless/detekt setup covers every module (including :benchmark, which uses no
 * convention plugin), build-logic and the Gradle scripts, without cross-project configuration.
 */
class QualityConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        check(this == rootProject) { "readebooks.quality must be applied to the root project only" }
        configureSpotless()
        configureDetekt()
    }

    private fun Project.configureSpotless() {
        pluginManager.apply(libs.pluginId("spotless"))
        val ktlintVersion = libs.findVersion("ktlint").get().requiredVersion
        extensions.configure<SpotlessExtension> {
            // ktlint reads .editorconfig (android_studio code style, max line length 120).
            kotlin {
                target("**/src/**/*.kt")
                targetExclude(EXCLUDES)
                ktlint(ktlintVersion)
            }
            kotlinGradle {
                target("**/*.gradle.kts")
                targetExclude(EXCLUDES)
                ktlint(ktlintVersion)
            }
            format("misc") {
                target("**/*.toml", "**/*.yml", "**/*.yaml", "**/*.properties", ".gitignore", ".editorconfig")
                targetExclude(EXCLUDES + "gradle/wrapper/**")
                trimTrailingWhitespace()
                endWithNewline()
            }
            format("markdown") {
                // Trailing whitespace is meaningful in Markdown (hard line break), see .editorconfig.
                target("**/*.md")
                targetExclude(EXCLUDES)
                endWithNewline()
            }
        }
    }

    private fun Project.configureDetekt() {
        pluginManager.apply(libs.pluginId("detekt"))
        extensions.configure<DetektExtension> {
            buildUponDefaultConfig = true
            parallel = true
            config.setFrom(file("config/detekt/detekt.yml"))
            val baseline = file("config/detekt/baseline.xml")
            if (baseline.exists()) this.baseline = baseline
        }
        tasks.named<Detekt>("detekt") {
            setSource(
                fileTree(rootDir) {
                    include("**/src/**/*.kt")
                    exclude(EXCLUDES)
                },
            )
            jvmTarget = "17"
            reports {
                html.required.set(true)
                xml.required.set(true)
                sarif.required.set(true)
                txt.required.set(false)
                md.required.set(false)
            }
        }
    }

    private companion object {
        val EXCLUDES = listOf(
            "**/build/**",
            "**/.gradle/**",
            "**/.kotlin/**",
            "**/generated/**",
            ".claude/**",
            ".git/**",
            "core/testing/src/main/resources/fixtures/**",
        )
    }
}
