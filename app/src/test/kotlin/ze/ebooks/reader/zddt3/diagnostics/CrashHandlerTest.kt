package ze.ebooks.reader.zddt3.diagnostics

import java.io.File
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** T0.8 / NFR-05: the crash handler records (if opted in) and always delegates to the previous handler. */
class CrashHandlerTest {
    private class RecordingReporter(private val failWith: Throwable? = null) : CrashReporter {
        val recorded = mutableListOf<Throwable>()
        override val isEnabled = true
        override fun setEnabled(enabled: Boolean) = Unit
        override fun log(message: String) = Unit
        override fun recordException(throwable: Throwable) {
            failWith?.let { throw it }
            recorded += throwable
        }
    }

    private class RecordingHandler : Thread.UncaughtExceptionHandler {
        val calls = mutableListOf<Pair<Thread, Throwable>>()
        override fun uncaughtException(t: Thread, e: Throwable) {
            calls += t to e
        }
    }

    private var original: Thread.UncaughtExceptionHandler? = null

    @BeforeEach
    fun saveDefault() {
        original = Thread.getDefaultUncaughtExceptionHandler()
    }

    @AfterEach
    fun restoreDefault() {
        Thread.setDefaultUncaughtExceptionHandler(original)
    }

    @Test
    fun `NFR_05 handler records then delegates to previous handler`() {
        val reporter = RecordingReporter()
        val previous = RecordingHandler()
        val crash = IllegalStateException()

        CrashHandler(reporter, previous).uncaughtException(Thread.currentThread(), crash)

        assertEquals(listOf(crash), reporter.recorded)
        assertEquals(listOf(Thread.currentThread() to crash), previous.calls)
    }

    @Test
    fun `NFR_05 handler still delegates when the reporter fails`() {
        val previous = RecordingHandler()
        val crash = IllegalStateException()

        CrashHandler(RecordingReporter(failWith = RuntimeException()), previous)
            .uncaughtException(Thread.currentThread(), crash)

        assertEquals(listOf(Thread.currentThread() to crash), previous.calls)
    }

    @Test
    fun `NFR_05 disabled local reporter writes nothing but still delegates`(@TempDir dir: File) {
        val reporter = LocalCrashReporter(InMemoryCrashReportingPreference(), dir, AppInfo("0.1.0", 1, 36))
        val previous = RecordingHandler()

        CrashHandler(reporter, previous).uncaughtException(Thread.currentThread(), RuntimeException())

        assertTrue(dir.listFiles().isNullOrEmpty())
        assertEquals(1, previous.calls.size)
    }

    @Test
    fun `NFR_05 install chains the current default handler and is idempotent`() {
        val previous = RecordingHandler()
        Thread.setDefaultUncaughtExceptionHandler(previous)
        val reporter = RecordingReporter()

        CrashHandler.install(reporter)
        val installed = Thread.getDefaultUncaughtExceptionHandler()
        assertTrue(installed is CrashHandler)
        CrashHandler.install(reporter)
        assertSame(installed, Thread.getDefaultUncaughtExceptionHandler())

        val crash = RuntimeException()
        installed?.uncaughtException(Thread.currentThread(), crash)
        assertEquals(listOf(crash), reporter.recorded)
        assertEquals(listOf(Thread.currentThread() to crash), previous.calls)
    }
}
