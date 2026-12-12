package ze.ebooks.reader.zddt3.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import ze.ebooks.reader.zddt3.R
import ze.ebooks.reader.zddt3.core.designsystem.component.ReaderScaffold
import ze.ebooks.reader.zddt3.core.designsystem.theme.ReaderAppTheme
import ze.ebooks.reader.zddt3.core.designsystem.theme.ThemePreviews

/** Sample arguments used by placeholder links until real data exists (T0.3). */
internal const val SAMPLE_BOOK_ID = 1L
internal const val SAMPLE_GROUP_KEY = "sample"

/** One instance of every route, in spec order; placeholders link to all of them. */
internal val placeholderDestinations: List<AppRoute> = listOf(
    Onboarding,
    Library,
    BookList(kind = BookListKind.AUTHOR, key = SAMPLE_GROUP_KEY),
    BookDetails(bookId = SAMPLE_BOOK_ID),
    Reader(bookId = SAMPLE_BOOK_ID),
    Annotations,
    Settings,
    Backup,
    About,
)

/** Stable, obfuscation-proof name of a route, used for test tags. */
internal val AppRoute.routeName: String
    get() = when (this) {
        Onboarding -> "Onboarding"
        Library -> "Library"
        is BookList -> "BookList"
        is BookDetails -> "BookDetails"
        is Reader -> "Reader"
        Annotations -> "Annotations"
        Settings -> "Settings"
        Backup -> "Backup"
        About -> "About"
    }

/** Screen title of a route. */
@get:StringRes
internal val AppRoute.titleRes: Int
    get() = when (this) {
        Onboarding -> R.string.route_onboarding
        Library -> R.string.route_library
        is BookList -> R.string.route_book_list
        is BookDetails -> R.string.route_book_details
        is Reader -> R.string.route_reader
        Annotations -> R.string.route_annotations
        Settings -> R.string.route_settings
        Backup -> R.string.route_backup
        About -> R.string.route_about
    }

@get:StringRes
private val BookListKind.labelRes: Int
    get() = when (this) {
        BookListKind.AUTHOR -> R.string.book_list_kind_author
        BookListKind.SERIES -> R.string.book_list_kind_series
        BookListKind.COLLECTION -> R.string.book_list_kind_collection
        BookListKind.FOLDER -> R.string.book_list_kind_folder
    }

internal fun screenTestTag(route: AppRoute) = "screen:${route.routeName}"

internal fun linkTestTag(route: AppRoute) = "link:${route.routeName}"

/** Human-readable route arguments, one line each. */
@Composable
private fun routeArguments(route: AppRoute): List<String> = when (route) {
    is BookList -> listOf(
        stringResource(R.string.route_arg_kind, stringResource(route.kind.labelRes)),
        stringResource(R.string.route_arg_key, route.key),
    )

    is BookDetails -> listOf(stringResource(R.string.route_arg_book_id, route.bookId))

    is Reader -> listOf(
        stringResource(R.string.route_arg_book_id, route.bookId),
        stringResource(R.string.route_arg_locator, route.locator ?: stringResource(R.string.route_arg_none)),
    )

    Onboarding, Library, Annotations, Settings, Backup, About -> emptyList()
}

/**
 * Temporary screen for a route (T0.3): shows the route name and arguments, plus buttons to every other
 * route so the whole graph can be walked. Replaced by feature screens in later tasks.
 *
 * @param onNavigateUp shows an up button when not null (null on the start destination).
 */
@Composable
internal fun PlaceholderScreen(
    route: AppRoute,
    onNavigate: (AppRoute) -> Unit,
    modifier: Modifier = Modifier,
    onNavigateUp: (() -> Unit)? = null,
) {
    ReaderScaffold(
        title = stringResource(route.titleRes),
        onNavigateUp = onNavigateUp,
        modifier = modifier.testTag(screenTestTag(route)),
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.placeholder_message),
                    style = MaterialTheme.typography.bodyLarge,
                )
                routeArguments(route).forEach { line ->
                    Text(text = line, style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    text = stringResource(R.string.placeholder_go_to),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp).semantics { heading() },
                )
                placeholderDestinations
                    .filter { it.routeName != route.routeName }
                    .forEach { destination ->
                        OutlinedButton(
                            onClick = { onNavigate(destination) },
                            modifier = Modifier.fillMaxWidth().testTag(linkTestTag(destination)),
                        ) {
                            Text(text = stringResource(destination.titleRes))
                        }
                    }
            }
        }
    }
}

private class RoutePreviewProvider : PreviewParameterProvider<AppRoute> {
    override val values: Sequence<AppRoute> = placeholderDestinations.asSequence()
}

@ThemePreviews
@Composable
private fun PlaceholderScreenPreview(@PreviewParameter(RoutePreviewProvider::class) route: AppRoute) {
    ReaderAppTheme {
        PlaceholderScreen(route = route, onNavigate = {}, onNavigateUp = {}.takeIf { route != Library })
    }
}
