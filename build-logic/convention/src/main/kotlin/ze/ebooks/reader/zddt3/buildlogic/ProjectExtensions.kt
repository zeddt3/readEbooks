package ze.ebooks.reader.zddt3.buildlogic

import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

fun VersionCatalog.lib(alias: String) = findLibrary(alias).get()

fun VersionCatalog.pluginId(alias: String): String = findPlugin(alias).get().get().pluginId

/** ":feature:reader" -> "ze.ebooks.reader.zddt3.feature.reader" */
fun Project.defaultNamespace(): String =
    ProjectConfig.NAMESPACE_ROOT + path.replace(':', '.').replace('-', '_')
