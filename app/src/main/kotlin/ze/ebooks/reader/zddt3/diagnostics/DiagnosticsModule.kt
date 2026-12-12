package ze.ebooks.reader.zddt3.diagnostics

import android.content.Context
import android.os.Build
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import javax.inject.Singleton
import ze.ebooks.reader.zddt3.BuildConfig

@Module
@InstallIn(SingletonComponent::class)
object DiagnosticsModule {
    @Provides
    @Singleton
    fun provideCrashReportingPreference(@ApplicationContext context: Context): CrashReportingPreference =
        SharedPreferencesCrashReportingPreference(
            context.getSharedPreferences(SharedPreferencesCrashReportingPreference.FILE_NAME, Context.MODE_PRIVATE),
        )

    @Provides
    @Singleton
    fun provideCrashReporter(
        @ApplicationContext context: Context,
        preference: CrashReportingPreference,
    ): CrashReporter = LocalCrashReporter(
        preference = preference,
        directory = File(context.filesDir, LocalCrashReporter.DIRECTORY_NAME),
        appInfo = AppInfo(
            versionName = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE,
            sdkInt = Build.VERSION.SDK_INT,
        ),
    )
}
