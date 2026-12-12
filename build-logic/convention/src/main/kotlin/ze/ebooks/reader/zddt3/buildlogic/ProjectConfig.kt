package ze.ebooks.reader.zddt3.buildlogic

import org.gradle.api.JavaVersion

/** Platform targets fixed by docs/specs.md "Quyết định mặc định". */
object ProjectConfig {
    const val NAMESPACE_ROOT = "ze.ebooks.reader.zddt3"
    const val COMPILE_SDK = 37

    /** Compose 1.13 (BOM 2026.12.00) requires android-37.1. */
    const val COMPILE_SDK_MINOR = 1
    const val TARGET_SDK = 36
    const val MIN_SDK = 26
    val JAVA_VERSION = JavaVersion.VERSION_17
}
