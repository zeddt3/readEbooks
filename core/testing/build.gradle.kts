import org.gradle.api.file.FileSystemOperations
import javax.inject.Inject

plugins {
    // Compose: FakeReaderNavigator implements the @Composable ReaderNavigator.Content.
    id("readebooks.android.library.compose")
}

dependencies {
    api(projects.core.model)
    api(projects.domain)
    api(projects.engine.api)
    api(platform(libs.junit5.bom))
    api(libs.junit5.jupiter)
    api(libs.kotlinx.coroutines.test)

    testImplementation(libs.turbine)
    testImplementation(libs.mockk)
}

// ---------------------------------------------------------------------------------------------
// T0.6 test fixtures (docs/specs.md "Dữ liệu test (fixtures)", tools/fixtures/README.md).
//
// Small fixtures are committed once, in src/main/resources/fixtures/ (classpath for unit tests).
// The instrumented copy (assets path "fixtures/") is produced at build time from the same files,
// so the repo does not store them twice. Large fixtures go to src/main/resources/fixtures/generated/
// (gitignored) and are packaged neither as Java resources nor as assets.
// ---------------------------------------------------------------------------------------------

val fixturesToolDir = rootProject.layout.projectDirectory.dir("tools/fixtures")
val fixturesResourceDir = layout.projectDirectory.dir("src/main/resources/fixtures")
val isWindows = System.getProperty("os.name").lowercase().contains("windows")
val fixturesVenvPython = fixturesToolDir.file(if (isWindows) ".venv/Scripts/python.exe" else ".venv/bin/python")
// Host interpreter used only to create the venv; override with -Pfixtures.python=/path/to/python3.
val hostPython = providers.gradleProperty("fixtures.python").orElse(if (isWindows) "python" else "python3")
// small | large | all (default: all, i.e. every "Script" fixture in the spec table).
val fixturesMode = providers.gradleProperty("fixtures.mode").orElse("all")

val setupFixturesVenv by tasks.registering(Exec::class) {
    group = "fixtures"
    description = "Creates tools/fixtures/.venv and installs the pinned fixture generator requirements."
    inputs.file(fixturesToolDir.file("requirements.txt"))
    inputs.file(fixturesToolDir.file("setup_venv.py"))
    outputs.file(fixturesToolDir.file(".venv/.requirements.sha256"))
    workingDir(fixturesToolDir)
    executable(hostPython.get())
    args("-I", fixturesToolDir.file("setup_venv.py").asFile.absolutePath)
}

val generateFixtures by tasks.registering(Exec::class) {
    group = "fixtures"
    description = "Regenerates test fixtures with tools/fixtures/make_fixtures.py (-Pfixtures.mode=small|large|all)."
    dependsOn(setupFixturesVenv)
    // No declared outputs on purpose: the files live in a source directory read by other tasks,
    // and the generator is cheap (a few seconds), so it simply runs every time it is requested.
    workingDir(rootProject.layout.projectDirectory)
    executable(fixturesVenvPython.asFile.absolutePath)
    args(
        "-I",
        fixturesToolDir.file("make_fixtures.py").asFile.absolutePath,
        "--${fixturesMode.get()}",
        "--out",
        fixturesResourceDir.asFile.absolutePath,
    )
}

// When fixtures are regenerated in the same build, every other task of this module (resources, assets,
// tests) must see the new files. Ordering only: no task depends on the generator.
tasks.configureEach {
    if (name != "generateFixtures" && name != "setupFixturesVenv") {
        mustRunAfter(generateFixtures)
    }
}

/** Copies the committed small fixtures into a generated assets root (assets path "fixtures/"). */
abstract class CopyFixtureAssets : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val fixtures: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @get:Inject
    abstract val fs: FileSystemOperations

    @TaskAction
    fun copy() {
        fs.sync {
            into(outputDir)
            from(fixtures) { into("fixtures") }
        }
    }
}

val copyFixtureAssets by tasks.registering(CopyFixtureAssets::class) {
    fixtures.from(fileTree(fixturesResourceDir) { exclude("generated/**") })
    outputDir.set(layout.buildDirectory.dir("generated/fixtureAssets"))
}

androidComponents {
    onVariants { variant ->
        // Keep the large generated fixtures out of the AAR / consumers' classpaths; tests read them from disk.
        variant.packaging.resources.excludes.add("fixtures/generated/**")
        variant.sources.assets?.addGeneratedSourceDirectory(copyFixtureAssets, CopyFixtureAssets::outputDir)
    }
}
