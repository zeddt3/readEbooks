package ze.ebooks.reader.zddt3.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute

/**
 * App navigation graph: the 9 type-safe routes of docs/specs.md "Màn hình & điều hướng".
 * Start destination is [Library]; [Onboarding] gating comes with T1.1.
 */
@Composable
fun ReaderNavHost(modifier: Modifier = Modifier, navController: NavHostController = rememberNavController()) {
    val navigate: (AppRoute) -> Unit = { route -> navController.navigate(route) { launchSingleTop = true } }
    val navigateUp: () -> Unit = { navController.navigateUp() }

    NavHost(navController = navController, startDestination = Library, modifier = modifier) {
        composable<Onboarding> {
            PlaceholderScreen(route = Onboarding, onNavigate = navigate, onNavigateUp = navigateUp)
        }
        composable<Library> {
            PlaceholderScreen(route = Library, onNavigate = navigate)
        }
        composable<BookList> { entry ->
            PlaceholderScreen(route = entry.toRoute<BookList>(), onNavigate = navigate, onNavigateUp = navigateUp)
        }
        composable<BookDetails> { entry ->
            PlaceholderScreen(route = entry.toRoute<BookDetails>(), onNavigate = navigate, onNavigateUp = navigateUp)
        }
        composable<Reader> { entry ->
            PlaceholderScreen(route = entry.toRoute<Reader>(), onNavigate = navigate, onNavigateUp = navigateUp)
        }
        composable<Annotations> {
            PlaceholderScreen(route = Annotations, onNavigate = navigate, onNavigateUp = navigateUp)
        }
        composable<Settings> {
            PlaceholderScreen(route = Settings, onNavigate = navigate, onNavigateUp = navigateUp)
        }
        composable<Backup> {
            PlaceholderScreen(route = Backup, onNavigate = navigate, onNavigateUp = navigateUp)
        }
        composable<About> {
            PlaceholderScreen(route = About, onNavigate = navigate, onNavigateUp = navigateUp)
        }
    }
}
