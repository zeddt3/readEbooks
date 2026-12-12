package ze.ebooks.reader.zddt3.core.designsystem

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import ze.ebooks.reader.zddt3.core.designsystem.component.NAVIGATE_UP_TEST_TAG
import ze.ebooks.reader.zddt3.core.designsystem.component.ReaderTopAppBar
import ze.ebooks.reader.zddt3.core.designsystem.theme.ReaderAppTheme

/** T0.3 / NFR-10: icons have a content description and touch targets are at least 48 dp. */
@RunWith(RobolectricTestRunner::class)
class AccessibilityTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun NFR_10_navigateUpHasContentDescriptionAndMinTouchTarget() {
        var clicks = 0
        composeRule.setContent {
            ReaderAppTheme { ReaderTopAppBar(title = "", onNavigateUp = { clicks++ }) }
        }
        val label = RuntimeEnvironment.getApplication().getString(R.string.designsystem_navigate_up)

        composeRule.onNodeWithContentDescription(label).assertExists()
        val upButton = composeRule.onNodeWithTag(NAVIGATE_UP_TEST_TAG)
        // M3 icon buttons draw 40 dp but extend their touch bounds to the 48 dp minimum.
        val touchBounds = upButton.fetchSemanticsNode().touchBoundsInRoot
        val minPx = with(composeRule.density) { 48.dp.toPx() }
        assertTrue("touch width ${touchBounds.width} < $minPx", touchBounds.width >= minPx)
        assertTrue("touch height ${touchBounds.height} < $minPx", touchBounds.height >= minPx)
        upButton.performClick()
        composeRule.waitForIdle()
        assertEquals(1, clicks)
    }

    @Test
    fun NFR_10_noUpButtonWithoutCallback() {
        composeRule.setContent { ReaderAppTheme { ReaderTopAppBar(title = "") } }

        composeRule.onNodeWithTag(NAVIGATE_UP_TEST_TAG).assertDoesNotExist()
    }
}
