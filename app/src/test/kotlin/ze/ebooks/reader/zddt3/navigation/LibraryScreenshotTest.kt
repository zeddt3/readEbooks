package ze.ebooks.reader.zddt3.navigation

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import ze.ebooks.reader.zddt3.core.designsystem.theme.ReaderAppTheme

/** T0.3: Roborazzi golden images of placeholder screens (light/dark). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class LibraryScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun capture(route: AppRoute, darkTheme: Boolean) {
        composeRule.setContent {
            ReaderAppTheme(darkTheme = darkTheme) {
                PlaceholderScreen(route = route, onNavigate = {}, onNavigateUp = {}.takeIf { route != Library })
            }
        }
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    fun libraryPlaceholder_light() = capture(Library, darkTheme = false)

    @Test
    fun libraryPlaceholder_dark() = capture(Library, darkTheme = true)

    @Test
    fun readerPlaceholder_light() = capture(Reader(SAMPLE_BOOK_ID), darkTheme = false)

    /** Default UI language is Vietnamese (docs/specs.md "Quyết định mặc định"). */
    @Test
    @Config(qualifiers = "+vi")
    fun libraryPlaceholder_vietnamese_light() = capture(Library, darkTheme = false)
}
