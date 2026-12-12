package ze.ebooks.reader.zddt3.core.model

/** Kind of annotation, as in the `annotation` table (ANN-01, ANN-02). */
enum class AnnotationType { BOOKMARK, HIGHLIGHT, NOTE }

/**
 * Highlight colour (ANN-03): five fixed colours plus the underline option.
 * Stored by name, so the actual ARGB values can follow the current theme.
 */
enum class AnnotationColor { YELLOW, GREEN, BLUE, PINK, ORANGE, UNDERLINE }

/**
 * A bookmark, highlight or note (ANN-01..04), mirroring the `annotation` table of the data model.
 * Anchored with layout-independent locators plus surrounding text so it survives font changes.
 *
 * Note: inside this package the name shadows `kotlin.Annotation`; import it explicitly elsewhere.
 */
data class Annotation(
    /** Stable id used for backup/sync and Undo (softDelete/restore). */
    val uuid: String,
    val bookId: Long,
    val type: AnnotationType,
    val startLocator: Locator,
    /** null for bookmarks, which mark a single position. */
    val endLocator: Locator? = null,
    /** Selected text (ANN-02) or the bookmark excerpt (ANN-01). */
    val text: String? = null,
    /** Up to 50 characters before the selection, used to re-anchor. */
    val contextBefore: String? = null,
    /** Up to 50 characters after the selection, used to re-anchor. */
    val contextAfter: String? = null,
    /** null for bookmarks / uncoloured notes. */
    val color: AnnotationColor? = null,
    val note: String? = null,
    /** Epoch milliseconds. */
    val createdAt: Long,
    /** Epoch milliseconds. */
    val updatedAt: Long,
    /** Soft-delete flag: Undo within 5 seconds, also propagated by backup/sync. */
    val deleted: Boolean = false,
)
