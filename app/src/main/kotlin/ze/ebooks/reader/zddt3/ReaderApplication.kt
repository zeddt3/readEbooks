package ze.ebooks.reader.zddt3

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import ze.ebooks.reader.zddt3.diagnostics.CrashHandler
import ze.ebooks.reader.zddt3.diagnostics.CrashReporter
import ze.ebooks.reader.zddt3.diagnostics.StrictModeInitializer

/** Hilt root of the app. LeakCanary (debug only) installs itself; no code needed here. */
@HiltAndroidApp
class ReaderApplication : Application() {
    @Inject
    lateinit var crashReporter: CrashReporter

    override fun onCreate() {
        if (BuildConfig.DEBUG) StrictModeInitializer.enable()
        super.onCreate()
        // The handler is always chained, but records nothing unless the user opted in (default OFF).
        CrashHandler.install(crashReporter)
    }
}
