package ze.ebooks.reader.zddt3.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Root Material 3 theme of the app (light/dark).
 *
 * @param darkTheme use the dark scheme; follows the system by default.
 * @param dynamicColor use wallpaper-based colors on Android 12+; off by default so the app looks the
 * same on every device until branding is decided.
 */
@Composable
fun ReaderAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme: ColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> ReaderDarkColorScheme

        else -> ReaderLightColorScheme
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = ReaderTypography,
        shapes = ReaderShapes,
        content = content,
    )
}
