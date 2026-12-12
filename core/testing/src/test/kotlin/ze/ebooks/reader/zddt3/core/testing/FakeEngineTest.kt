package ze.ebooks.reader.zddt3.core.testing

import android.net.Uri
import app.cash.turbine.test
import io.mockk.mockk
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import ze.ebooks.reader.zddt3.core.model.BookFormat
import ze.ebooks.reader.zddt3.core.model.ReaderError
import ze.ebooks.reader.zddt3.core.model.ReaderSettings
import ze.ebooks.reader.zddt3.core.model.Res
import ze.ebooks.reader.zddt3.core.model.Theme
import ze.ebooks.reader.zddt3.engine.api.BookSource
import ze.ebooks.reader.zddt3.engine.api.Decoration
import ze.ebooks.reader.zddt3.engine.api.NavigatorEvent
import ze.ebooks.reader.zddt3.engine.api.SearchHit
import ze.ebooks.reader.zddt3.engine.api.TextSelection

class FakeEngineTest {
    private val source = BookSource.Content(mockk<Uri>())
    private val pages = listOf(TestData.locator(0.0), TestData.locator(0.5), TestData.locator(1.0))

    @Test
    fun `FMT_01 engine returns configured results and records calls`() = runTest {
        val publication = FakePublication()
        val engine = FakeDocumentEngine(openResult = { Res.Ok(publication) })

        assertEquals(Res.Ok(TestData.metadata()), engine.readMetadata(source, BookFormat.EPUB))
        assertEquals(Res.Ok(publication), engine.open(source, BookFormat.EPUB))
        engine.openResult = { Res.Err(ReaderError.DrmProtected) }
        assertEquals(Res.Err(ReaderError.DrmProtected), engine.open(source, BookFormat.EPUB))

        assertEquals(listOf(source to BookFormat.EPUB), engine.readMetadataCalls)
        assertEquals(2, engine.openCalls.size)
    }

    @Test
    fun `NAV_04 search emits matching hits only`() = runTest {
        val hit1 = SearchHit(TestData.locator(0.1), "Ch 1", "the quick fox")
        val hit2 = SearchHit(TestData.locator(0.2), null, "a lazy dog")
        val publication = FakePublication(searchHits = listOf(hit1, hit2))

        assertEquals(listOf(hit1), publication.search("QUICK", ignoreDiacritics = true).toList())
        assertEquals(listOf("QUICK" to true), publication.searches)
    }

    @Test
    fun `publication close and cover`() = runTest {
        val publication = FakePublication()
        assertNull(publication.cover(200))
        publication.use { }
        assertTrue(publication.isClosed)
    }

    @Test
    fun `RDR_01 navigator pages forward and backward within bounds`() = runTest {
        val navigator = FakePublication(pages = pages).createNavigator(null, ReaderSettings()) as FakeReaderNavigator

        assertEquals(pages[0], navigator.currentLocator.value)
        assertFalse(navigator.goBackward())
        assertTrue(navigator.goForward())
        assertTrue(navigator.goForward())
        assertEquals(pages[2], navigator.currentLocator.value)
        assertFalse(navigator.goForward())
        assertTrue(navigator.goBackward())
        assertEquals(pages[1], navigator.currentLocator.value)
    }

    @Test
    fun `NAV_02 go jumps to any locator and starts at initial`() = runTest {
        val publication = FakePublication(pages = pages)
        val navigator = publication.createNavigator(pages[1], ReaderSettings())
        assertEquals(pages[1], navigator.currentLocator.value)
        assertSame(navigator, publication.navigators.single())

        val elsewhere = TestData.locator(0.7)
        assertTrue(navigator.go(elsewhere))
        assertEquals(elsewhere, navigator.currentLocator.value)
        assertFalse(navigator.goForward()) // not one of the known pages
    }

    @Test
    fun `DSP settings, ANN_03 decorations and ANN_02 selection are recorded`() = runTest {
        val navigator = FakeReaderNavigator(pages = pages)
        val night = ReaderSettings(theme = Theme.NIGHT)
        navigator.submitSettings(night)
        assertEquals(night, navigator.settings)

        val decoration = Decoration("a", pages[1], Decoration.Style.HIGHLIGHT, colorArgb = 0xFFFFFF00.toInt())
        navigator.setDecorations("highlights", listOf(decoration))
        navigator.setDecorations("search", emptyList())
        assertEquals(mapOf("highlights" to listOf(decoration), "search" to emptyList()), navigator.decorations)

        navigator.selection.test {
            assertNull(awaitItem())
            val selection = TextSelection(pages[1], "word")
            navigator.select(selection)
            assertEquals(selection, awaitItem())
            navigator.clearSelection()
            assertNull(awaitItem())
        }
    }

    @Test
    fun `RDR_01 navigator events reach collectors`() = runTest {
        val navigator = FakeReaderNavigator()
        navigator.events.test {
            assertTrue(navigator.emitEvent(NavigatorEvent.CenterTapped))
            assertTrue(navigator.emitEvent(NavigatorEvent.ExternalLink("https://example.org")))
            assertEquals(NavigatorEvent.CenterTapped, awaitItem())
            assertEquals(NavigatorEvent.ExternalLink("https://example.org"), awaitItem())
        }
    }
}
