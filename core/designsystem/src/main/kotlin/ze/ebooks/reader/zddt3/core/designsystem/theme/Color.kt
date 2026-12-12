package ze.ebooks.reader.zddt3.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme

/*
 * App chrome color schemes. Branding is not decided yet (docs/questions.md), so these are the
 * Material 3 baseline palettes, which meet WCAG AA contrast for on-* pairs (NFR-10).
 * Reading themes (Day, Night, Sepia, Console; DSP-01) belong to the reader, not to this scheme.
 */

/** Light app scheme (Material 3 baseline). */
internal val ReaderLightColorScheme: ColorScheme = lightColorScheme()

/** Dark app scheme (Material 3 baseline). */
internal val ReaderDarkColorScheme: ColorScheme = darkColorScheme()
