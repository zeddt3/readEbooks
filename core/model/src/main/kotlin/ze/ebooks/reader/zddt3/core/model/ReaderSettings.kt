package ze.ebooks.reader.zddt3.core.model

/** Display settings applied by a navigator (DSP-*). Ranges are documented, enforced by the settings UI. */
data class ReaderSettings(
    val theme: Theme = Theme.DAY,
    /** null = the book's own default font. */
    val fontFamily: String? = null,
    /** 12..40 */
    val fontSizeSp: Int = 18,
    /** 300..700 */
    val fontWeight: Int = 400,
    /** 1.0..2.5 */
    val lineHeight: Float = 1.4f,
    /** 0..64 */
    val marginDp: Int = 16,
    val justify: Boolean = true,
    val hyphenate: Boolean = false,
    /** false = page turning. */
    val scroll: Boolean = false,
    val twoPageLandscape: Boolean = true,
)
