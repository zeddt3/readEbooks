package ze.ebooks.reader.zddt3.diagnostics

/** Non-identifying facts about the build and device platform included in a crash report. */
data class AppInfo(
    val versionName: String,
    val versionCode: Int,
    val sdkInt: Int,
)

/**
 * Formats an anonymized crash report.
 *
 * Exception messages are dropped on purpose: they often carry file paths, book titles or URIs. The report
 * keeps only exception class names, stack frames, the app version and the SDK level.
 */
object CrashReportFormatter {
    const val MAX_CAUSE_DEPTH = 8
    const val MAX_FRAMES_PER_THROWABLE = 64

    fun format(
        throwable: Throwable,
        appInfo: AppInfo,
        timestampMillis: Long,
        breadcrumbs: List<String> = emptyList(),
    ): String = buildString {
        appendLine("app_version=${appInfo.versionName} (${appInfo.versionCode})")
        appendLine("sdk_int=${appInfo.sdkInt}")
        appendLine("timestamp_ms=$timestampMillis")
        appendLine()
        var current: Throwable? = throwable
        var depth = 0
        val seen = HashSet<Throwable>()
        while (current != null && depth < MAX_CAUSE_DEPTH && seen.add(current)) {
            if (depth > 0) append("Caused by: ")
            appendLine(current.javaClass.name)
            current.stackTrace.take(MAX_FRAMES_PER_THROWABLE).forEach { frame ->
                appendLine("    at ${frame.className}.${frame.methodName}(${frame.fileName}:${frame.lineNumber})")
            }
            current = current.cause
            depth++
        }
        if (breadcrumbs.isNotEmpty()) {
            appendLine()
            appendLine("breadcrumbs:")
            breadcrumbs.forEach { appendLine("    $it") }
        }
    }
}
