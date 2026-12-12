package ze.ebooks.reader.zddt3.diagnostics

import android.content.SharedPreferences
import androidx.core.content.edit

/** Storage of the crash-reporting opt-in flag. */
interface CrashReportingPreference {
    var isEnabled: Boolean
}

/**
 * Minimal [SharedPreferences]-backed flag, defaulting to OFF.
 *
 * TODO(T1.18): move this flag into the DataStore settings of :core:datastore and expose the toggle in Settings.
 */
class SharedPreferencesCrashReportingPreference(
    private val preferences: SharedPreferences,
) : CrashReportingPreference {
    override var isEnabled: Boolean
        get() = preferences.getBoolean(KEY_ENABLED, false)
        set(value) = preferences.edit { putBoolean(KEY_ENABLED, value) }

    companion object {
        const val FILE_NAME = "diagnostics"
        const val KEY_ENABLED = "crash_reporting_enabled"
    }
}
