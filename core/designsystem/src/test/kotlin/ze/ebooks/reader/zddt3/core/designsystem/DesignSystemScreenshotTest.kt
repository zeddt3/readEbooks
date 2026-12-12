package ze.ebooks.reader.zddt3.core.designsystem

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import ze.ebooks.reader.zddt3.core.designsystem.component.EmptyState
import ze.ebooks.reader.zddt3.core.designsystem.component.ReaderScaffold
import ze.ebooks.reader.zddt3.core.designsystem.theme.ReaderAppTheme

/** T0.3: Roborazzi golden images of the shared components (light/dark). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class DesignSystemScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun placeholderScaffold_light() = capture(darkTheme = false) { ScaffoldSample() }

    @Test
    fun placeholderScaffold_dark() = capture(darkTheme = true) { ScaffoldSample() }

    @Test
    fun emptyStateWithAction_light() = capture(darkTheme = false) { EmptyStateSample() }

    @Test
    fun emptyStateWithAction_dark() = capture(darkTheme = true) { EmptyStateSample() }

    private fun capture(darkTheme: Boolean, content: @Composable () -> Unit) {
        composeRule.setContent { ReaderAppTheme(darkTheme = darkTheme, content = content) }
        composeRule.onRoot().captureRoboImage()
    }
}

@Composable
private fun ScaffoldSample() {
    ReaderScaffold(title = stringResource(R.string.designsystem_preview_title), onNavigateUp = {}) { padding ->
        EmptyState(
            title = stringResource(R.string.designsystem_preview_empty_title),
            message = stringResource(R.string.designsystem_preview_empty_message),
            modifier = Modifier.fillMaxSize().padding(padding),
        )
    }
}

@Composable
private fun EmptyStateSample() {
    Surface {
        EmptyState(
            title = stringResource(R.string.designsystem_preview_empty_title),
            message = stringResource(R.string.designsystem_preview_empty_message),
            actionLabel = stringResource(R.string.designsystem_preview_empty_action),
            onAction = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}
