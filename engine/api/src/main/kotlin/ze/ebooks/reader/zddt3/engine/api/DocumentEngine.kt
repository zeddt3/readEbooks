package ze.ebooks.reader.zddt3.engine.api

import kotlinx.coroutines.flow.Flow
import ze.ebooks.reader.zddt3.core.model.BookFormat
import ze.ebooks.reader.zddt3.core.model.BookMetadata
import ze.ebooks.reader.zddt3.core.model.Locator
import ze.ebooks.reader.zddt3.core.model.ReaderSettings
import ze.ebooks.reader.zddt3.core.model.Res
import ze.ebooks.reader.zddt3.core.model.TocItem

/** Where a book's bytes come from: a SAF/MediaStore document, or an entry inside a ZIP (T2.6). */
sealed interface BookSource {
    data class Content(val uri: android.net.Uri) : BookSource
    data class ZipEntry(val archive: android.net.Uri, val entryPath: String) : BookSource
}

/** One rendering engine (EPUB/Readium, PDF/Pdfium, ...) handling a set of formats (FMT-01). */
interface DocumentEngine {
    val formats: Set<BookFormat>

    /** LIB-01: metadata without fully opening the book. */
    suspend fun readMetadata(source: BookSource, format: BookFormat): Res<BookMetadata>

    suspend fun open(source: BookSource, format: BookFormat): Res<Publication>
}

/** An opened book. Must be closed to release native resources. */
interface Publication : AutoCloseable {
    val metadata: BookMetadata
    val toc: List<TocItem>
    val isFixedLayout: Boolean

    suspend fun cover(maxWidthPx: Int): android.graphics.Bitmap?

    /** NAV-04: emits results progressively; cancelled by cancelling the collector. */
    fun search(query: String, ignoreDiacritics: Boolean): Flow<SearchHit>

    fun createNavigator(initial: Locator?, settings: ReaderSettings): ReaderNavigator
}

/** NAV-04 search result. */
data class SearchHit(val locator: Locator, val chapterTitle: String?, val snippet: String)

/** ANN-02 current text selection. */
data class TextSelection(val locator: Locator, val text: String)

/** Something painted over the text: highlights (ANN-03), search hits (NAV-04), TTS sentence (UTL-01). */
data class Decoration(val id: String, val locator: Locator, val style: Style, val colorArgb: Int) {
    enum class Style { HIGHLIGHT, UNDERLINE, SEARCH_HIT, TTS_SENTENCE }
}

/** One-shot events from the navigator (RDR-01 centre tap, T2.7 footnotes, external links). */
sealed interface NavigatorEvent {
    data object CenterTapped : NavigatorEvent
    data class FootnoteRequested(val html: String) : NavigatorEvent
    data class ExternalLink(val url: String) : NavigatorEvent
}
