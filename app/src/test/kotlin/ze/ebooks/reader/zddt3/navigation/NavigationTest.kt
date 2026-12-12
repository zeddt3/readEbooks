package ze.ebooks.reader.zddt3.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import ze.ebooks.reader.zddt3.R
import ze.ebooks.reader.zddt3.core.designsystem.component.NAVIGATE_UP_TEST_TAG
import ze.ebooks.reader.zddt3.core.designsystem.theme.ReaderAppTheme

/** T0.3: every route of docs/specs.md "Màn hình & điều hướng" can be opened (Robolectric, no emulator). */
@RunWith(RobolectricTestRunner::class)
class NavigationTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var navController: NavHostController

    private fun setNavHost() {
        composeRule.setContent {
            navController = rememberNavController()
            ReaderAppTheme { ReaderNavHost(navController = navController) }
        }
    }

    private fun string(@StringRes id: Int, vararg args: Any): String =
        RuntimeEnvironment.getApplication().getString(id, *args)

    private fun assertOnScreen(route: AppRoute) {
        composeRule.onNodeWithTag(screenTestTag(route)).assertIsDisplayed()
        composeRule.onNodeWithText(string(route.titleRes)).assertIsDisplayed()
    }

    private fun openFromCurrentScreen(route: AppRoute) {
        composeRule.onNodeWithTag(linkTestTag(route)).performScrollTo().performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun specDefinesExactlyNineRoutes() {
        assertEquals(9, placeholderDestinations.size)
        assertEquals(9, placeholderDestinations.map { it.routeName }.toSet().size)
    }

    @Test
    fun startDestinationIsLibraryWithoutUpButton() {
        setNavHost()

        assertOnScreen(Library)
        composeRule.onNodeWithTag(NAVIGATE_UP_TEST_TAG).assertDoesNotExist()
    }

    @Test
    fun everyRouteOpensFromLibraryAndNavigatesBackUp() {
        setNavHost()

        placeholderDestinations.filter { it != Library }.forEach { route ->
            openFromCurrentScreen(route)
            assertOnScreen(route)

            composeRule.onNodeWithTag(NAVIGATE_UP_TEST_TAG).performClick()
            composeRule.waitForIdle()
            assertOnScreen(Library)
        }
    }

    @Test
    fun everyRouteOpensFromAnotherNonRootRoute() {
        setNavHost()
        openFromCurrentScreen(Settings)

        // Walk Settings -> every other route, chaining from screen to screen.
        var current: AppRoute = Settings
        placeholderDestinations.filter { it != Settings }.forEach { route ->
            openFromCurrentScreen(route)
            assertOnScreen(route)
            current = route
        }
        assertEquals(About, current)
    }

    @Test
    fun bookListShowsKindAndKey() {
        setNavHost()
        openFromCurrentScreen(BookList(BookListKind.AUTHOR, SAMPLE_GROUP_KEY))

        composeRule.onNodeWithText(string(R.string.route_arg_kind, string(R.string.book_list_kind_author)))
            .assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.route_arg_key, SAMPLE_GROUP_KEY)).assertIsDisplayed()
    }

    @Test
    fun bookDetailsShowsBookId() {
        setNavHost()
        openFromCurrentScreen(BookDetails(SAMPLE_BOOK_ID))

        composeRule.onNodeWithText(string(R.string.route_arg_book_id, SAMPLE_BOOK_ID)).assertIsDisplayed()
    }

    @Test
    fun readerWithoutLocatorShowsNone() {
        setNavHost()
        openFromCurrentScreen(Reader(SAMPLE_BOOK_ID))

        composeRule.onNodeWithText(string(R.string.route_arg_book_id, SAMPLE_BOOK_ID)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.route_arg_locator, string(R.string.route_arg_none)))
            .assertIsDisplayed()
    }

    @Test
    fun typedArgumentsSurviveNavigation() {
        setNavHost()
        val locator = """{"href":"chapter1.xhtml","progression":0.5}"""

        composeRule.runOnIdle { navController.navigate(Reader(bookId = 42L, locator = locator)) }
        composeRule.waitForIdle()
        composeRule.onNodeWithText(string(R.string.route_arg_book_id, 42L)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.route_arg_locator, locator)).assertIsDisplayed()

        composeRule.runOnIdle { navController.navigate(BookList(BookListKind.FOLDER, "content://tree/books")) }
        composeRule.waitForIdle()
        composeRule.onNodeWithText(string(R.string.route_arg_kind, string(R.string.book_list_kind_folder)))
            .assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.route_arg_key, "content://tree/books")).assertIsDisplayed()
    }
}
