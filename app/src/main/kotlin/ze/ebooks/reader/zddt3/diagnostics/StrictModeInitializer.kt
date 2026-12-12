package ze.ebooks.reader.zddt3.diagnostics

import android.os.StrictMode

/** Debug-only StrictMode: logs violations (no penaltyDeath) so the app stays usable while developing. */
object StrictModeInitializer {
    fun enable() {
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder()
                .detectAll()
                .penaltyLog()
                .build(),
        )
        // detectAll() already covers API-gated checks (e.g. unsafe intent launch on API 31+) per device level.
        StrictMode.setVmPolicy(
            StrictMode.VmPolicy.Builder()
                .detectAll()
                .penaltyLog()
                .build(),
        )
    }
}
