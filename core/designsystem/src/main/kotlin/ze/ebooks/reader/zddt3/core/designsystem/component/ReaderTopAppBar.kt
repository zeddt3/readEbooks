package ze.ebooks.reader.zddt3.core.designsystem.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import ze.ebooks.reader.zddt3.core.designsystem.R
import ze.ebooks.reader.zddt3.core.designsystem.theme.ReaderAppTheme
import ze.ebooks.reader.zddt3.core.designsystem.theme.ThemePreviews

/** Test tag of the "navigate up" button of [ReaderTopAppBar]. */
const val NAVIGATE_UP_TEST_TAG = "designsystem:navigateUp"

/**
 * Small top app bar used by every screen.
 *
 * NFR-10: the up button is a 48 dp [IconButton] with a content description for TalkBack.
 *
 * @param onNavigateUp shows an up button when not null.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateUp: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = { Text(text = title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        modifier = modifier,
        navigationIcon = {
            if (onNavigateUp != null) {
                IconButton(onClick = onNavigateUp, modifier = Modifier.testTag(NAVIGATE_UP_TEST_TAG)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.designsystem_navigate_up),
                    )
                }
            }
        },
        actions = actions,
    )
}

@ThemePreviews
@Composable
private fun ReaderTopAppBarPreview() {
    ReaderAppTheme {
        ReaderTopAppBar(title = stringResource(R.string.designsystem_preview_title), onNavigateUp = {})
    }
}
