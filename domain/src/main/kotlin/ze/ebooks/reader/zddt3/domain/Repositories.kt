package ze.ebooks.reader.zddt3.domain

import kotlinx.coroutines.flow.Flow
import ze.ebooks.reader.zddt3.core.model.Annotation
import ze.ebooks.reader.zddt3.core.model.BookSummary
import ze.ebooks.reader.zddt3.core.model.Locator
import ze.ebooks.reader.zddt3.core.model.ReadingStatus
import ze.ebooks.reader.zddt3.core.model.Res
import ze.ebooks.reader.zddt3.core.model.ScanReport

/** Library of books (LIB-01..06). */
interface LibraryRepository {
    /** LIB-02, LIB-03, LIB-06: hidden books are never emitted. */
    fun observeBooks(query: LibraryQuery): Flow<List<BookSummary>>

    /** LIB-01: [incremental] = only files whose mtime changed. */
    suspend fun scan(incremental: Boolean = true): ScanReport

    /** LIB-03 */
    suspend fun setStatus(bookId: Long, status: ReadingStatus)

    /** LIB-03 */
    suspend fun setFavorite(bookId: Long, favorite: Boolean)

    /** LIB-06: "only hide from library". */
    suspend fun hide(bookId: Long)

    /** LIB-06: "delete file" (to the 30-day trash when the app has permission). */
    suspend fun deleteFile(bookId: Long): Res<Unit>
}

/** Reading progress (NAV-03, T1.11). */
interface ProgressRepository {
    fun observe(bookId: Long): Flow<Locator?>

    /** Callers debounce for 1 second. */
    suspend fun save(bookId: Long, locator: Locator)
}

/** Bookmarks, highlights and notes (ANN-01..04). */
interface AnnotationRepository {
    /** Non-deleted annotations of one book. */
    fun observe(bookId: Long): Flow<List<Annotation>>

    /** Insert, or replace the annotation with the same uuid. */
    suspend fun upsert(annotation: Annotation)

    /** Undo within 5 seconds via [restore]. */
    suspend fun softDelete(uuid: String)

    suspend fun restore(uuid: String)

    /** ANN-04: export one book's annotations as Markdown. */
    suspend fun exportMarkdown(bookId: Long, out: java.io.OutputStream)
}
