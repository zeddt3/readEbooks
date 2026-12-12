package ze.ebooks.reader.zddt3.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ze.ebooks.reader.zddt3.core.designsystem.R
import ze.ebooks.reader.zddt3.core.designsystem.theme.ReaderAppTheme
import ze.ebooks.reader.zddt3.core.designsystem.theme.ThemePreviews

/**
 * Centered message for screens without content (empty library, no annotations…), with an optional
 * action button. The title is marked as a heading for TalkBack (NFR-10).
 */
@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Button(onClick = onAction) { Text(text = actionLabel) }
        }
    }
}

@ThemePreviews
@Composable
private fun EmptyStatePreview() {
    ReaderAppTheme {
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
}
