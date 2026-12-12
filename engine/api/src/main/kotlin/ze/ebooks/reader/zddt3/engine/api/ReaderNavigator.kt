package ze.ebooks.reader.zddt3.engine.api

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import ze.ebooks.reader.zddt3.core.model.Locator
import ze.ebooks.reader.zddt3.core.model.ReaderSettings

/** Renders a [Publication] and handles paging/scrolling (RDR-01), settings (DSP-*) and decorations (ANN-*). */
interface ReaderNavigator {
    val currentLocator: StateFlow<Locator>
    val selection: StateFlow<TextSelection?>
    val events: Flow<NavigatorEvent>

    @Composable
    fun Content(modifier: Modifier)

    suspend fun go(locator: Locator, animated: Boolean = false): Boolean

    fun goForward(): Boolean

    fun goBackward(): Boolean

    fun submitSettings(settings: ReaderSettings)

    /** Replaces all decorations of [group] (e.g. "highlights", "search", "tts"). */
    fun setDecorations(group: String, decorations: List<Decoration>)

    fun clearSelection()
}
