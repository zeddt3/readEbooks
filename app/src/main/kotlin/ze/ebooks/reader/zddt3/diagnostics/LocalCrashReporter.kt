package ze.ebooks.reader.zddt3.diagnostics

import java.io.File
import java.io.IOException

/**
 * Default [CrashReporter]: never touches the network. When opted in, it keeps the last crash as a small
 * anonymized text file in app-private storage ([directory]) so a later, approved channel can surface it.
 */
class LocalCrashReporter(
    private val preference: CrashReportingPreference,
    private val directory: File,
    private val appInfo: AppInfo,
    private val clock: () -> Long = System::currentTimeMillis,
) : CrashReporter {
    private val breadcrumbs = ArrayDeque<String>()

    /** The single file holding the most recent report. */
    val lastCrashFile: File get() = File(directory, LAST_CRASH_FILE_NAME)

    override val isEnabled: Boolean get() = preference.isEnabled

    override fun setEnabled(enabled: Boolean) {
        preference.isEnabled = enabled
        if (!enabled) {
            synchronized(breadcrumbs) { breadcrumbs.clear() }
            lastCrashFile.delete()
        }
    }

    override fun log(message: String) {
        if (!isEnabled) return
        synchronized(breadcrumbs) {
            if (breadcrumbs.size == MAX_BREADCRUMBS) breadcrumbs.removeFirst()
            breadcrumbs.addLast(message.take(MAX_BREADCRUMB_LENGTH))
        }
    }

    override fun recordException(throwable: Throwable) {
        if (!isEnabled) return
        val crumbs = synchronized(breadcrumbs) { breadcrumbs.toList() }
        val report = CrashReportFormatter.format(throwable, appInfo, clock(), crumbs)
        try {
            directory.mkdirs()
            lastCrashFile.writeText(report)
        } catch (_: IOException) {
            // Reporting must never make things worse; drop the report.
        } catch (_: SecurityException) {
            // Same as above.
        }
    }

    companion object {
        const val DIRECTORY_NAME = "crash"
        const val LAST_CRASH_FILE_NAME = "last_crash.txt"
        const val MAX_BREADCRUMBS = 20
        const val MAX_BREADCRUMB_LENGTH = 200
    }
}
