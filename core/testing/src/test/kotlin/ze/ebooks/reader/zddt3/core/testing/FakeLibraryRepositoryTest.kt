package ze.ebooks.reader.zddt3.core.testing

import app.cash.turbine.test
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import ze.ebooks.reader.zddt3.core.model.ReaderError
import ze.ebooks.reader.zddt3.core.model.ReadingStatus
import ze.ebooks.reader.zddt3.core.model.Res
import ze.ebooks.reader.zddt3.core.model.ScanReport
import ze.ebooks.reader.zddt3.domain.BookGroup
import ze.ebooks.reader.zddt3.domain.BookGroupKind
import ze.ebooks.reader.zddt3.domain.LibraryQuery
import ze.ebooks.reader.zddt3.domain.LibrarySort
import kotlin.time.Duration.Companion.seconds

class FakeLibraryRepositoryTest {
    private val repo = FakeLibraryRepository()

    private suspend fun ids(query: LibraryQuery = LibraryQuery()) = repo.observeBooks(query).first().map { it.id }

    @Test
    fun `LIB_03 status and favourite changes are emitted`() = runTest {
        repo.addBook(TestData.bookSummary(id = 1))
        repo.observeBooks(LibraryQuery(status = ReadingStatus.READING)).test {
            assertEquals(emptyList<Long>(), awaitItem().map { it.id })
            repo.setStatus(1, ReadingStatus.READING)
            assertEquals(listOf(1L), awaitItem().map { it.id })
            repo.setFavorite(1, true)
            assertTrue(awaitItem().single().favorite)
        }
    }

    @Test
    fun `LIB_03 favouritesOnly is independent of status`() = runTest {
        repo.setBooks(
            listOf(
                TestData.bookSummary(id = 1, favorite = true, status = ReadingStatus.FINISHED),
                TestData.bookSummary(id = 2),
            ),
        )
        assertEquals(listOf(1L), ids(LibraryQuery(favoritesOnly = true)))
    }

    @Test
    fun `LIB_06 hidden books are not emitted`() = runTest {
        repo.setBooks(listOf(TestData.bookSummary(id = 1), TestData.bookSummary(id = 2)))
        repo.hide(1)
        assertEquals(listOf(2L), ids())
        assertTrue(repo.isHidden(1))
    }

    @Test
    fun `LIB_06 search matches title or author ignoring case`() = runTest {
        repo.setBooks(
            listOf(
                TestData.bookSummary(id = 1, title = "Dune", authors = listOf("Frank Herbert")),
                TestData.bookSummary(id = 2, title = "Emma", authors = listOf("Jane Austen")),
            ),
        )
        assertEquals(listOf(1L), ids(LibraryQuery(searchText = "dUNE")))
        assertEquals(listOf(2L), ids(LibraryQuery(searchText = "austen")))
        assertEquals(2, ids(LibraryQuery(searchText = "  ")).size)
    }

    @Test
    fun `LIB_06 sort orders`() = runTest {
        repo.setBooks(
            listOf(
                TestData.bookSummary(id = 1, title = "b", authors = listOf("Z"), addedAt = 10, sizeBytes = 3),
                TestData.bookSummary(id = 2, title = "C", authors = listOf("x"), addedAt = 30, lastOpenedAt = 5),
                TestData.bookSummary(id = 3, title = "a", authors = listOf("y"), addedAt = 20, lastOpenedAt = 9),
            ),
        )
        assertEquals(listOf(3L, 2L, 1L), ids(LibraryQuery(sort = LibrarySort.RECENTLY_OPENED)))
        assertEquals(listOf(2L, 3L, 1L), ids(LibraryQuery(sort = LibrarySort.RECENTLY_ADDED)))
        assertEquals(listOf(3L, 1L, 2L), ids(LibraryQuery(sort = LibrarySort.TITLE)))
        assertEquals(listOf(2L, 3L, 1L), ids(LibraryQuery(sort = LibrarySort.AUTHOR)))
        assertEquals(listOf(1L, 2L, 3L), ids(LibraryQuery(sort = LibrarySort.SIZE)))
    }

    @Test
    fun `LIB_02 LIB_04 group filters`() = runTest {
        repo.addBook(TestData.bookSummary(id = 1, authors = listOf("A"), series = "S"), folder = "Download")
        repo.addBook(TestData.bookSummary(id = 2, authors = listOf("B")), collections = setOf("Fav"))
        assertEquals(listOf(1L), ids(LibraryQuery(group = BookGroup(BookGroupKind.AUTHOR, "A"))))
        assertEquals(listOf(1L), ids(LibraryQuery(group = BookGroup(BookGroupKind.SERIES, "S"))))
        assertEquals(listOf(1L), ids(LibraryQuery(group = BookGroup(BookGroupKind.FOLDER, "Download"))))
        assertEquals(listOf(2L), ids(LibraryQuery(group = BookGroup(BookGroupKind.COLLECTION, "Fav"))))
    }

    @Test
    fun `LIB_01 scan returns the configured report and records calls`() = runTest {
        val report = ScanReport(added = 3, updated = 1, missing = 2, errors = 1, duration = 2.seconds)
        repo.scanReport = report
        assertEquals(report, repo.scan())
        repo.scan(incremental = false)
        assertEquals(listOf(true, false), repo.scanCalls)
    }

    @Test
    fun `LIB_06 deleteFile removes the book on success`() = runTest {
        repo.addBook(TestData.bookSummary(id = 1))
        assertEquals(Res.Ok(Unit), repo.deleteFile(1))
        assertEquals(null, repo.book(1))
        assertEquals(Res.Err(ReaderError.FileNotFound), repo.deleteFile(1))
    }

    @Test
    fun `LIB_06 deleteFile failure keeps the book`() = runTest {
        repo.addBook(TestData.bookSummary(id = 1))
        repo.deleteFileResult = Res.Err(ReaderError.PermissionDenied)
        assertEquals(Res.Err(ReaderError.PermissionDenied), repo.deleteFile(1))
        assertEquals(listOf(1L), ids())
    }

    @Test
    fun `updates to unknown books are ignored`() = runTest {
        repo.setStatus(42, ReadingStatus.READING)
        repo.hide(42)
        assertEquals(emptyList<Long>(), ids())
    }
}
