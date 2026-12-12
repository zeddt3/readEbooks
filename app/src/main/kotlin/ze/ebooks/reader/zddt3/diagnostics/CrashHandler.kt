package ze.ebooks.reader.zddt3.diagnostics

/**
 * Uncaught-exception handler that hands the crash to [reporter] (which ignores it unless opted in) and then
 * always delegates to the [previous] default handler so the platform still shows/kills the process as usual.
 */
class CrashHandler(
    private val reporter: CrashReporter,
    private val previous: Thread.UncaughtExceptionHandler?,
) : Thread.UncaughtExceptionHandler {
    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        try {
            reporter.recordException(throwable)
        } catch (_: Throwable) {
            // Never let reporting hide the original crash.
        } finally {
            previous?.uncaughtException(thread, throwable)
        }
    }

    companion object {
        /** Installs a [CrashHandler] as the default handler, chaining the current one. Idempotent. */
        fun install(reporter: CrashReporter) {
            val current = Thread.getDefaultUncaughtExceptionHandler()
            if (current is CrashHandler) return
            Thread.setDefaultUncaughtExceptionHandler(CrashHandler(reporter, current))
        }
    }
}
