package ze.ebooks.reader.zddt3.core.designsystem.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ze.ebooks.reader.zddt3.core.designsystem.R
import ze.ebooks.reader.zddt3.core.designsystem.theme.ReaderAppTheme
import ze.ebooks.reader.zddt3.core.designsystem.theme.ThemePreviews

/**
 * Standard screen frame: [ReaderTopAppBar] + content. Insets are handled by [Scaffold], so it works
 * with edge-to-edge; [content] receives the padding to apply.
 *
 * @param onNavigateUp shows an up button in the top bar when not null.
 */
@Composable
fun ReaderScaffold(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateUp: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = { ReaderTopAppBar(title = title, onNavigateUp = onNavigateUp, actions = actions) },
        content = content,
    )
}

@ThemePreviews
@Composable
private fun ReaderScaffoldPreview() {
    ReaderAppTheme {
        ReaderScaffold(title = stringResource(R.string.designsystem_preview_title), onNavigateUp = {}) { padding ->
            EmptyState(
                title = stringResource(R.string.designsystem_preview_empty_title),
                message = stringResource(R.string.designsystem_preview_empty_message),
                modifier = Modifier.fillMaxSize().padding(padding),
            )
        }
    }
}
