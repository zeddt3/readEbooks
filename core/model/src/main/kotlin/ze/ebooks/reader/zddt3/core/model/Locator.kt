package ze.ebooks.reader.zddt3.core.model

/** Layout-independent position, compatible with the Readium Locator (ANN-*, NAV-*, progress saving). */
data class Locator(
    /** Reflowable: chapter path; fixed layout: "page". */
    val href: String,
    val mediaType: String,
    /** 0..1 within [href]. */
    val progression: Double,
    /** 0..1 within the whole book. */
    val totalProgression: Double,
    /** PDF/DjVu only, 1-based. */
    val page: Int? = null,
    /** 50 characters before the position, used to re-anchor (ANN-02). */
    val textBefore: String? = null,
    val textHighlight: String? = null,
    val textAfter: String? = null,
)

/** Table of contents entry (NAV-02). */
data class TocItem(val title: String, val locator: Locator, val children: List<TocItem> = emptyList())

/** Metadata read from a book file (LIB-01). */
data class BookMetadata(
    val title: String,
    val authors: List<String>,
    val language: String?,
    val series: String?,
    val seriesIndex: Float?,
)
