package ze.ebooks.reader.zddt3.core.model

/** One row of the library grid/list (LIB-01..06): what the library screen needs, nothing more. */
data class BookSummary(
    val id: Long,
    val fingerprint: Fingerprint,
    val title: String,
    val authors: List<String>,
    val format: BookFormat,
    /** Cached cover image path, null when there is none (yet). */
    val coverPath: String?,
    val status: ReadingStatus,
    val favorite: Boolean,
    /** 0..1 from `reading_progress`, null when the book was never opened. */
    val progression: Double?,
    val series: String? = null,
    val seriesIndex: Float? = null,
    /** Epoch milliseconds. */
    val addedAt: Long,
    /** Epoch milliseconds, null when never opened. */
    val lastOpenedAt: Long? = null,
    /** Size of the primary file in bytes, used for sorting by size (LIB-06). */
    val sizeBytes: Long,
    /** LIB-01: a file that could not be read is still listed, with an error label. */
    val unreadable: Boolean = false,
)
