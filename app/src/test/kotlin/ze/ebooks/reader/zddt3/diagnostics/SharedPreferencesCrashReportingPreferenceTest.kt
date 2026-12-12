package ze.ebooks.reader.zddt3.diagnostics

import android.content.Context
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** T0.8 / NFR-08: the persisted opt-in flag defaults to OFF and survives re-creation. */
@RunWith(RobolectricTestRunner::class)
class SharedPreferencesCrashReportingPreferenceTest {
    private fun newPreference() = SharedPreferencesCrashReportingPreference(
        RuntimeEnvironment.getApplication().getSharedPreferences(
            SharedPreferencesCrashReportingPreference.FILE_NAME,
            Context.MODE_PRIVATE,
        ),
    )

    @Test
    fun NFR_08_optInFlagDefaultsToOff() {
        assertFalse(newPreference().isEnabled)
    }

    @Test
    fun NFR_08_optInFlagIsPersisted() {
        newPreference().isEnabled = true
        assertTrue(newPreference().isEnabled)

        newPreference().isEnabled = false
        assertFalse(newPreference().isEnabled)
    }
}
