package ze.ebooks.reader.zddt3.core.testing

import ze.ebooks.reader.zddt3.core.model.Annotation
import ze.ebooks.reader.zddt3.core.model.AnnotationColor
import ze.ebooks.reader.zddt3.core.model.AnnotationType
import ze.ebooks.reader.zddt3.core.model.BookFormat
import ze.ebooks.reader.zddt3.core.model.BookMetadata
import ze.ebooks.reader.zddt3.core.model.BookSummary
import ze.ebooks.reader.zddt3.core.model.Fingerprint
import ze.ebooks.reader.zddt3.core.model.Locator
import ze.ebooks.reader.zddt3.core.model.ReadingStatus

/** Builders with sensible defaults for tests. Override only what the test cares about. */
object TestData {
    /** A valid fingerprint derived from [seed] (40 lowercase hex chars). */
    fun fingerprint(seed: Long = 1): Fingerprint = Fingerprint("%040x".format(seed))

    fun locator(
        totalProgression: Double = 0.0,
        href: String = "chapter1.xhtml",
        mediaType: String = "application/xhtml+xml",
        progression: Double = totalProgression,
        page: Int? = null,
        textHighlight: String? = null,
    ): Locator = Locator(
        href = href,
        mediaType = mediaType,
        progression = progression,
        totalProgression = totalProgression,
        page = page,
        textHighlight = textHighlight,
    )

    fun metadata(
        title: String = "Test Book",
        authors: List<String> = listOf("Test Author"),
        language: String? = "en",
        series: String? = null,
        seriesIndex: Float? = null,
    ): BookMetadata = BookMetadata(title, authors, language, series, seriesIndex)

    @Suppress("LongParameterList")
    fun bookSummary(
        id: Long = 1,
        title: String = "Book $id",
        authors: List<String> = listOf("Author $id"),
        format: BookFormat = BookFormat.EPUB,
        status: ReadingStatus = ReadingStatus.UNREAD,
        favorite: Boolean = false,
        progression: Double? = null,
        series: String? = null,
        seriesIndex: Float? = null,
        addedAt: Long = id,
        lastOpenedAt: Long? = null,
        sizeBytes: Long = 1_000L * id,
        unreadable: Boolean = false,
    ): BookSummary = BookSummary(
        id = id,
        fingerprint = fingerprint(id),
        title = title,
        authors = authors,
        format = format,
        coverPath = null,
        status = status,
        favorite = favorite,
        progression = progression,
        series = series,
        seriesIndex = seriesIndex,
        addedAt = addedAt,
        lastOpenedAt = lastOpenedAt,
        sizeBytes = sizeBytes,
        unreadable = unreadable,
    )

    @Suppress("LongParameterList")
    fun annotation(
        uuid: String = "uuid-1",
        bookId: Long = 1,
        type: AnnotationType = AnnotationType.HIGHLIGHT,
        start: Locator = locator(0.1),
        end: Locator? = if (type == AnnotationType.BOOKMARK) null else locator(0.11),
        text: String? = "highlighted text",
        color: AnnotationColor? = if (type == AnnotationType.HIGHLIGHT) AnnotationColor.YELLOW else null,
        note: String? = null,
        createdAt: Long = 0,
        updatedAt: Long = createdAt,
        deleted: Boolean = false,
    ): Annotation = Annotation(
        uuid = uuid,
        bookId = bookId,
        type = type,
        startLocator = start,
        endLocator = end,
        text = text,
        color = color,
        note = note,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deleted = deleted,
    )
}
