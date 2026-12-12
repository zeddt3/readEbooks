package ze.ebooks.reader.zddt3.core.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Guards the default values fixed by the "Code contracts" section of docs/specs.md. */
class ContractDefaultsTest {
    @Test
    fun `DSP ReaderSettings defaults match the contract`() {
        val settings = ReaderSettings()
        assertEquals(Theme.DAY, settings.theme)
        assertNull(settings.fontFamily)
        assertEquals(18, settings.fontSizeSp)
        assertEquals(400, settings.fontWeight)
        assertEquals(1.4f, settings.lineHeight)
        assertEquals(16, settings.marginDp)
        assertTrue(settings.justify)
        assertEquals(false, settings.hyphenate)
        assertEquals(false, settings.scroll)
        assertTrue(settings.twoPageLandscape)
    }

    @Test
    fun `Locator optional fields default to null`() {
        val locator = Locator(href = "page", mediaType = "application/pdf", progression = 0.0, totalProgression = 0.0)
        assertNull(locator.page)
        assertNull(locator.textBefore)
        assertNull(locator.textHighlight)
        assertNull(locator.textAfter)
    }

    @Test
    fun `Res Err carries a ReaderError and is a Res of any type`() {
        val result: Res<String> = Res.Err(ReaderError.Corrupted("bad zip"))
        assertEquals(ReaderError.Corrupted("bad zip"), (result as Res.Err).error)
    }

    @Test
    fun `ANN_01 annotation is not deleted by default`() {
        val locator = Locator(href = "c1", mediaType = "text/html", progression = 0.0, totalProgression = 0.0)
        val bookmark = Annotation(
            uuid = "u",
            bookId = 1,
            type = AnnotationType.BOOKMARK,
            startLocator = locator,
            createdAt = 1,
            updatedAt = 1,
        )
        assertEquals(false, bookmark.deleted)
        assertNull(bookmark.endLocator)
    }
}
