package ze.ebooks.reader.zddt3.core.testing

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.asStateFlow
import ze.ebooks.reader.zddt3.core.model.BookFormat
import ze.ebooks.reader.zddt3.core.model.BookMetadata
import ze.ebooks.reader.zddt3.core.model.Locator
import ze.ebooks.reader.zddt3.core.model.ReaderSettings
import ze.ebooks.reader.zddt3.core.model.Res
import ze.ebooks.reader.zddt3.core.model.TocItem
import ze.ebooks.reader.zddt3.engine.api.BookSource
import ze.ebooks.reader.zddt3.engine.api.Decoration
import ze.ebooks.reader.zddt3.engine.api.DocumentEngine
import ze.ebooks.reader.zddt3.engine.api.NavigatorEvent
import ze.ebooks.reader.zddt3.engine.api.Publication
import ze.ebooks.reader.zddt3.engine.api.ReaderNavigator
import ze.ebooks.reader.zddt3.engine.api.SearchHit
import ze.ebooks.reader.zddt3.engine.api.TextSelection

/** Configurable [DocumentEngine] (FMT-01). Records every call's source. */
class FakeDocumentEngine(
    override val formats: Set<BookFormat> = setOf(BookFormat.EPUB),
    var metadataResult: Res<BookMetadata> = Res.Ok(TestData.metadata()),
    var openResult: () -> Res<Publication> = { Res.Ok(FakePublication()) },
) : DocumentEngine {
    private val _readMetadataCalls = mutableListOf<Pair<BookSource, BookFormat>>()
    private val _openCalls = mutableListOf<Pair<BookSource, BookFormat>>()

    val readMetadataCalls: List<Pair<BookSource, BookFormat>> get() = _readMetadataCalls.toList()
    val openCalls: List<Pair<BookSource, BookFormat>> get() = _openCalls.toList()

    override suspend fun readMetadata(source: BookSource, format: BookFormat): Res<BookMetadata> {
        _readMetadataCalls += source to format
        return metadataResult
    }

    override suspend fun open(source: BookSource, format: BookFormat): Res<Publication> {
        _openCalls += source to format
        return openResult()
    }
}

/**
 * Configurable [Publication]. [search] emits the [searchHits] whose snippet contains the query (case-insensitive);
 * [ignoreDiacritics][search] is recorded but not applied. Navigators start at `initial`, else the first of [pages].
 */
class FakePublication(
    override val metadata: BookMetadata = TestData.metadata(),
    override val toc: List<TocItem> = emptyList(),
    override val isFixedLayout: Boolean = false,
    private val coverBitmap: Bitmap? = null,
    private val searchHits: List<SearchHit> = emptyList(),
    private val pages: List<Locator> = listOf(TestData.locator(0.0)),
) : Publication {
    var isClosed: Boolean = false
        private set

    private val _searches = mutableListOf<Pair<String, Boolean>>()
    private val _navigators = mutableListOf<FakeReaderNavigator>()

    /** `(query, ignoreDiacritics)` of every [search] call. */
    val searches: List<Pair<String, Boolean>> get() = _searches.toList()

    /** Navigators created by [createNavigator], in order. */
    val navigators: List<FakeReaderNavigator> get() = _navigators.toList()

    override suspend fun cover(maxWidthPx: Int): Bitmap? = coverBitmap

    override fun search(query: String, ignoreDiacritics: Boolean): Flow<SearchHit> {
        _searches += query to ignoreDiacritics
        return searchHits.filter { it.snippet.contains(query, ignoreCase = true) }.asFlow()
    }

    override fun createNavigator(initial: Locator?, settings: ReaderSettings): ReaderNavigator =
        FakeReaderNavigator(pages = pages, initial = initial ?: pages.first(), settings = settings)
            .also { _navigators += it }

    override fun close() {
        isClosed = true
    }
}

/**
 * [ReaderNavigator] over a fixed list of [pages]. [goForward]/[goBackward] step through [pages] (false at the
 * ends or when the current locator is not one of them); [go] jumps to any locator.
 */
class FakeReaderNavigator(
    private val pages: List<Locator> = listOf(TestData.locator(0.0)),
    initial: Locator = pages.first(),
    settings: ReaderSettings = ReaderSettings(),
) : ReaderNavigator {
    private val _currentLocator = MutableStateFlow(initial)
    private val _selection = MutableStateFlow<TextSelection?>(null)
    private val _events = MutableSharedFlow<NavigatorEvent>(extraBufferCapacity = EVENT_BUFFER)
    private val _decorations = mutableMapOf<String, List<Decoration>>()

    override val currentLocator: StateFlow<Locator> = _currentLocator.asStateFlow()
    override val selection: StateFlow<TextSelection?> = _selection.asStateFlow()
    override val events: SharedFlow<NavigatorEvent> = _events

    /** Last settings passed at creation or to [submitSettings]. */
    var settings: ReaderSettings = settings
        private set

    /** Current decorations per group. */
    val decorations: Map<String, List<Decoration>> get() = _decorations.toMap()

    @Composable
    override fun Content(modifier: Modifier) {
        // Renders nothing; occupies the minimum size allowed by the parent.
        Layout(content = {}, modifier = modifier) { _, constraints ->
            layout(constraints.minWidth, constraints.minHeight) {}
        }
    }

    override suspend fun go(locator: Locator, animated: Boolean): Boolean {
        _currentLocator.value = locator
        return true
    }

    override fun goForward(): Boolean = step(+1)

    override fun goBackward(): Boolean = step(-1)

    override fun submitSettings(settings: ReaderSettings) {
        this.settings = settings
    }

    override fun setDecorations(group: String, decorations: List<Decoration>) {
        _decorations[group] = decorations
    }

    override fun clearSelection() {
        _selection.value = null
    }

    /** Simulates the user selecting text (ANN-02). */
    fun select(selection: TextSelection) {
        _selection.value = selection
    }

    /** Simulates an event from the rendered content; returns false if the buffer is full. */
    fun emitEvent(event: NavigatorEvent): Boolean = _events.tryEmit(event)

    private fun step(delta: Int): Boolean {
        val index = pages.indexOf(_currentLocator.value)
        val target = pages.getOrNull(index + delta)
        if (index < 0 || target == null) return false
        _currentLocator.value = target
        return true
    }

    private companion object {
        const val EVENT_BUFFER = 64
    }
}
