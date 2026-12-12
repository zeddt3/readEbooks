package ze.ebooks.reader.zddt3.diagnostics

/**
 * Opt-in crash reporting seam (NFR-05, NFR-08).
 *
 * Reporting is OFF by default; nothing is recorded until the user opts in. Implementations must not
 * collect personal data (file paths, book titles, account info) and must keep the app fully offline
 * unless the project owner approves a backend (see docs/questions.md, T0.8).
 */
interface CrashReporter {
    /** Whether the user has opted in. Defaults to `false`. */
    val isEnabled: Boolean

    /** Persists the user's opt-in choice. Opting out also deletes any locally stored report. */
    fun setEnabled(enabled: Boolean)

    /** Adds a breadcrumb to the next report. Callers must not pass personal data. Ignored when disabled. */
    fun log(message: String)

    /** Records [throwable] (exception types and stack frames only). Ignored when disabled. */
    fun recordException(throwable: Throwable)
}
