package ze.ebooks.reader.zddt3.core.testing

import kotlin.time.Duration
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import ze.ebooks.reader.zddt3.core.model.BookSummary
import ze.ebooks.reader.zddt3.core.model.ReaderError
import ze.ebooks.reader.zddt3.core.model.ReadingStatus
import ze.ebooks.reader.zddt3.core.model.Res
import ze.ebooks.reader.zddt3.core.model.ScanReport
import ze.ebooks.reader.zddt3.domain.BookGroupKind
import ze.ebooks.reader.zddt3.domain.LibraryQuery
import ze.ebooks.reader.zddt3.domain.LibraryRepository
import ze.ebooks.reader.zddt3.domain.LibrarySort

/**
 * In-memory [LibraryRepository] (LIB-01..06).
 *
 * Fake semantics (the real repository defines the final ones): search is a case-insensitive substring match on
 * title and authors; TITLE/AUTHOR/SIZE sort ascending, RECENTLY_OPENED/RECENTLY_ADDED descending (never-opened
 * books last). Folder and collection membership are given per book via [addBook].
 */
class FakeLibraryRepository : LibraryRepository {
    private data class Entry(
        val summary: BookSummary,
        val hidden: Boolean,
        val folder: String?,
        val collections: Set<String>,
    )

    private val entries = MutableStateFlow<Map<Long, Entry>>(emptyMap())

    /** Returned by [scan]. */
    var scanReport: ScanReport = ScanReport(added = 0, updated = 0, missing = 0, errors = 0, duration = Duration.ZERO)

    /** Returned by [deleteFile] for a known book; on [Res.Ok] the book is removed. */
    var deleteFileResult: Res<Unit> = Res.Ok(Unit)

    private val _scanCalls = mutableListOf<Boolean>()

    /** `incremental` argument of every [scan] call, in order. */
    val scanCalls: List<Boolean> get() = _scanCalls.toList()

    fun addBook(book: BookSummary, folder: String? = null, collections: Set<String> = emptySet()) {
        entries.update { it + (book.id to Entry(book, hidden = false, folder = folder, collections = collections)) }
    }

    fun setBooks(books: List<BookSummary>) {
        entries.value = books.associate { it.id to Entry(it, hidden = false, folder = null, collections = emptySet()) }
    }

    /** Current state of a book, hidden or not; null when unknown or deleted. */
    fun book(bookId: Long): BookSummary? = entries.value[bookId]?.summary

    fun isHidden(bookId: Long): Boolean = entries.value[bookId]?.hidden == true

    override fun observeBooks(query: LibraryQuery): Flow<List<BookSummary>> =
        entries.map { map -> map.values.filter { it.matches(query) }.map { it.summary }.sortedWith(query.sort) }
            .distinctUntilChanged()

    override suspend fun scan(incremental: Boolean): ScanReport {
        _scanCalls += incremental
        return scanReport
    }

    override suspend fun setStatus(bookId: Long, status: ReadingStatus) =
        updateEntry(bookId) { it.copy(summary = it.summary.copy(status = status)) }

    override suspend fun setFavorite(bookId: Long, favorite: Boolean) =
        updateEntry(bookId) { it.copy(summary = it.summary.copy(favorite = favorite)) }

    override suspend fun hide(bookId: Long) = updateEntry(bookId) { it.copy(hidden = true) }

    override suspend fun deleteFile(bookId: Long): Res<Unit> {
        if (bookId !in entries.value) return Res.Err(ReaderError.FileNotFound)
        val result = deleteFileResult
        if (result is Res.Ok) entries.update { it - bookId }
        return result
    }

    private fun updateEntry(bookId: Long, transform: (Entry) -> Entry) {
        entries.update { map ->
            val entry = map[bookId] ?: return@update map
            map + (bookId to transform(entry))
        }
    }

    private fun Entry.matches(query: LibraryQuery): Boolean = !hidden &&
        (query.status == null || summary.status == query.status) &&
        (!query.favoritesOnly || summary.favorite) &&
        matchesText(query.searchText.trim()) &&
        matchesGroup(query)

    private fun Entry.matchesText(text: String): Boolean = text.isEmpty() ||
        summary.title.contains(text, ignoreCase = true) ||
        summary.authors.any { it.contains(text, ignoreCase = true) }

    private fun Entry.matchesGroup(query: LibraryQuery): Boolean {
        val group = query.group ?: return true
        return when (group.kind) {
            BookGroupKind.AUTHOR -> group.key in summary.authors
            BookGroupKind.SERIES -> summary.series == group.key
            BookGroupKind.COLLECTION -> group.key in collections
            BookGroupKind.FOLDER -> folder == group.key
        }
    }

    private fun List<BookSummary>.sortedWith(sort: LibrarySort): List<BookSummary> = when (sort) {
        LibrarySort.RECENTLY_OPENED -> sortedWith(compareByDescending(nullsFirst()) { it.lastOpenedAt })
        LibrarySort.RECENTLY_ADDED -> sortedByDescending { it.addedAt }
        LibrarySort.TITLE -> sortedBy { it.title.lowercase() }
        LibrarySort.AUTHOR -> sortedBy { it.authors.firstOrNull().orEmpty().lowercase() }
        LibrarySort.SIZE -> sortedBy { it.sizeBytes }
    }
}
