package ze.ebooks.reader.zddt3.diagnostics

import java.io.File
import java.io.FileNotFoundException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** T0.8 / NFR-08: crash reporting is opt-in, local-only and anonymized. */
class LocalCrashReporterTest {
    @TempDir
    lateinit var tempDir: File

    private val appInfo = AppInfo(versionName = "0.1.0", versionCode = 1, sdkInt = 36)

    private fun reporter(preference: CrashReportingPreference = InMemoryCrashReportingPreference()) =
        LocalCrashReporter(preference, File(tempDir, "crash"), appInfo, clock = { 1_000L })

    @Test
    fun `NFR_08 crash reporting is off by default`() {
        assertFalse(reporter().isEnabled)
    }

    @Test
    fun `NFR_08 nothing is recorded while disabled`() {
        val reporter = reporter()
        reporter.log("opened library")
        reporter.recordException(IllegalStateException("boom"))

        assertFalse(reporter.lastCrashFile.exists())
        assertFalse(File(tempDir, "crash").exists())
    }

    @Test
    fun `NFR_08 opted-in crash is written locally`() {
        val reporter = reporter().apply { setEnabled(true) }
        reporter.log("opened reader")
        reporter.recordException(IllegalStateException("boom"))

        val report = reporter.lastCrashFile.readText()
        assertTrue(report.contains("java.lang.IllegalStateException"))
        assertTrue(report.contains("app_version=0.1.0 (1)"))
        assertTrue(report.contains("sdk_int=36"))
        assertTrue(report.contains("timestamp_ms=1000"))
        assertTrue(report.contains("opened reader"))
    }

    @Test
    fun `NFR_08 opting out deletes the stored report and breadcrumbs`() {
        val preference = InMemoryCrashReportingPreference()
        val reporter = reporter(preference).apply { setEnabled(true) }
        reporter.log("secretless breadcrumb")
        reporter.recordException(RuntimeException())
        assertTrue(reporter.lastCrashFile.exists())

        reporter.setEnabled(false)
        assertFalse(preference.isEnabled)
        assertFalse(reporter.lastCrashFile.exists())

        reporter.setEnabled(true)
        reporter.recordException(RuntimeException())
        assertFalse(reporter.lastCrashFile.readText().contains("secretless breadcrumb"))
    }

    @Test
    fun `NFR_08 report contains no exception messages such as user file paths`() {
        val reporter = reporter().apply { setEnabled(true) }
        val userPath = "/storage/emulated/0/Books/Private Diary.epub"
        val crash = RuntimeException(
            "failed for user@example.com",
            FileNotFoundException("$userPath (No such file or directory)"),
        )
        reporter.recordException(crash)

        val report = reporter.lastCrashFile.readText()
        assertFalse(report.contains("/storage"))
        assertFalse(report.contains("Private Diary"))
        assertFalse(report.contains("user@example.com"))
        assertTrue(report.contains("Caused by: java.io.FileNotFoundException"))
        // Only the whitelisted header keys appear before the stack trace.
        val header = report.lineSequence().takeWhile { it.isNotEmpty() }.map { it.substringBefore('=') }.toList()
        assertEquals(listOf("app_version", "sdk_int", "timestamp_ms"), header)
    }

    @Test
    fun `NFR_08 breadcrumbs are bounded`() {
        val reporter = reporter().apply { setEnabled(true) }
        repeat(LocalCrashReporter.MAX_BREADCRUMBS + 5) { reporter.log("crumb-$it") }
        reporter.recordException(RuntimeException())

        val report = reporter.lastCrashFile.readText()
        assertFalse(report.contains("crumb-4\n"))
        assertTrue(report.contains("crumb-5\n"))
        assertTrue(report.contains("crumb-${LocalCrashReporter.MAX_BREADCRUMBS + 4}\n"))
    }

    @Test
    fun `NFR_08 self-referencing cause chain terminates`() {
        val reporter = reporter().apply { setEnabled(true) }
        val a = RuntimeException()
        val b = IllegalArgumentException(a)
        a.initCause(b)
        reporter.recordException(a)

        assertTrue(reporter.lastCrashFile.readText().contains("Caused by: java.lang.IllegalArgumentException"))
    }
}
