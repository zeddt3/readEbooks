package ze.ebooks.reader.zddt3.core.database

import android.database.sqlite.SQLiteConstraintException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import ze.ebooks.reader.zddt3.core.database.dao.AuthorName
import ze.ebooks.reader.zddt3.core.database.dao.BookSort
import ze.ebooks.reader.zddt3.core.database.dao.FtsQuery
import ze.ebooks.reader.zddt3.core.database.entity.DbReadingStatus

@RunWith(RobolectricTestRunner::class)
class BookDaoTest : DatabaseTestBase() {
    private val books get() = db.bookDao()
    private val files get() = db.bookFileDao()

    private suspend fun search(raw: String): List<String> =
        books.search(FtsQuery.prefix(raw).orEmpty()).first().map { it.title }

    @Test
    fun LIB_05_fingerprintIsUnique() = runTest {
        insertBook("aa")
        val result = runCatching { books.insert(book("aa", title = "Other")) }
        assertTrue(result.exceptionOrNull() is SQLiteConstraintException)
        assertEquals(1, books.observeLibrary(BookSort.TITLE).first().size)
    }

    @Test
    fun LIB_05_duplicatesShareOneBookFoundByFingerprint() = runTest {
        val id = insertBook("aa")
        files.insert(file(id, "a.epub"))
        files.insert(file(id, "copy of a.epub"))

        val found = books.findByFingerprint("aa")
        assertEquals(id, found?.id)
        assertEquals(listOf("a.epub", "copy of a.epub"), files.filesByBook(id).map { it.fileName })
        assertNull(books.findByFingerprint("bb"))
    }

    @Test
    fun LIB_06_ftsSearchesTitleAuthorsAndFileName() = runTest {
        val dune = insertBook("aa", "Dune")
        books.setAuthors(dune, listOf(AuthorName("Frank Herbert", "Herbert, Frank")))
        files.insert(file(dune, "sci_fi_classic.epub"))
        val other = insertBook("bb", "Người đua diều")
        books.setAuthors(other, listOf(AuthorName("Khaled Hosseini", "Hosseini, Khaled")))

        assertEquals(listOf("Dune"), search("dun"))
        assertEquals(listOf("Dune"), search("herb"))
        assertEquals(listOf("Dune"), search("classic"))
        assertEquals(listOf("Người đua diều"), search("người"))
        assertEquals(listOf("Người đua diều"), search("NGƯỜI hosseini"))
        assertEquals(emptyList<String>(), search("herbert hosseini"))
        // FTS syntax characters in user input never break the query.
        assertEquals(listOf("Dune"), search("\"dune* -"))
        assertEquals(emptyList<String>(), search("dune OR"))
        assertEquals("dune* or*", FtsQuery.prefix("Dune OR"))
        assertNull(FtsQuery.prefix(" *\"- "))
    }

    @Test
    fun LIB_06_ftsFollowsTitleAuthorAndFileChanges() = runTest {
        val id = insertBook("aa", "Old title")
        val fileId = files.insert(file(id, "first.pdf"))

        books.update(books.getById(id)?.copy(title = "Brand new") ?: error("missing"))
        assertEquals(emptyList<String>(), search("old"))
        assertEquals(listOf("Brand new"), search("brand"))

        books.setAuthors(id, listOf(AuthorName("Ann Smith", "Smith, Ann")))
        books.setAuthors(id, listOf(AuthorName("Bob Jones", "Jones, Bob")))
        assertEquals(emptyList<String>(), search("smith"))
        assertEquals(listOf("Brand new"), search("jones"))

        files.delete(fileId)
        assertEquals(emptyList<String>(), search("first"))

        books.delete(id)
        assertEquals(emptyList<String>(), search("brand"))
    }

    @Test
    fun LIB_06_hiddenAndDeletedBooksAreExcluded() = runTest {
        val visible = insertBook("aa", "Alpha one")
        val hidden = insertBook("bb", "Alpha two")
        val deleted = insertBook("cc", "Alpha three")
        books.setHidden(hidden, hidden = true, updatedAt = 2)
        books.softDelete(deleted, updatedAt = 2)

        assertEquals(listOf(visible), books.observeLibrary(BookSort.TITLE).first().map { it.id })
        assertEquals(listOf("Alpha one"), search("alpha"))
        // Data is kept: the hidden book is still found by fingerprint (SYN-02 re-attach).
        assertNotNull(books.findByFingerprint("bb"))
    }

    @Test
    fun LIB_06_sortOrders() = runTest {
        val a = books.insert(book("aa", "banana", addedAt = 1, lastOpenedAt = 50))
        val b = books.insert(book("bb", "Apple", addedAt = 3))
        val c = books.insert(book("cc", "cherry", addedAt = 2, lastOpenedAt = 90))
        files.insert(file(a, "a.epub", size = 10))
        files.insert(file(b, "b.epub", size = 30))
        files.insert(file(c, "c.epub", size = 20))
        books.setAuthors(a, listOf(AuthorName("Zed", "Zed")))
        books.setAuthors(c, listOf(AuthorName("Adam", "Adam")))

        suspend fun order(sort: BookSort) = books.observeLibrary(sort).first().map { it.id }
        assertEquals(listOf(b, a, c), order(BookSort.TITLE))
        assertEquals(listOf(b, c, a), order(BookSort.RECENTLY_ADDED))
        assertEquals(listOf(c, a, b), order(BookSort.RECENTLY_OPENED))
        assertEquals(listOf(b, c, a), order(BookSort.SIZE))
        assertEquals(listOf(c, a, b), order(BookSort.AUTHOR))
    }

    @Test
    fun LIB_02_authorsKeepOrderAndAreShared() = runTest {
        val a = insertBook("aa")
        val b = insertBook("bb")
        books.setAuthors(a, listOf(AuthorName("X", "X"), AuthorName("Y", "Y")))
        books.setAuthors(b, listOf(AuthorName("Y", "Y")))

        assertEquals(listOf("X", "Y"), db.authorDao().authorsForBook(a).map { it.name })
        val y = db.authorDao().findByName("Y") ?: error("missing")
        assertEquals(listOf(a, b), db.authorDao().observeBooksByAuthor(y.id).first().map { it.id }.sorted())
    }

    @Test
    fun LIB_03_statusFavoriteAndOpened() = runTest {
        val id = insertBook("aa")
        books.setStatus(id, DbReadingStatus.READING, updatedAt = 5)
        books.setFavorite(id, favorite = true, updatedAt = 6)
        books.markOpened(id, openedAt = 7)

        val book = books.getById(id) ?: error("missing")
        assertEquals(DbReadingStatus.READING, book.status)
        assertTrue(book.favorite)
        assertEquals(7L, book.lastOpenedAt)
        assertEquals(7L, book.updatedAt)
    }

    @Test
    fun enumsAreStoredAsText() = runTest {
        insertBook("aa")
        db.openHelper.readableDatabase.query("SELECT format, status FROM book").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("EPUB", cursor.getString(0))
            assertEquals("UNREAD", cursor.getString(1))
        }
    }

    @Test
    fun SYN_02_missingFileKeepsFirstTimestampAndCanReturn() = runTest {
        val id = insertBook("aa")
        val fileId = files.insert(file(id, "a.epub"))

        files.markMissing(fileId, since = 100)
        files.markMissing(fileId, since = 200)
        assertEquals(100L, files.getById(fileId)?.missingSince)
        assertEquals(listOf(fileId), files.missingBefore(cutoff = 150).map { it.id })
        assertEquals(emptyList<Long>(), files.missingBefore(cutoff = 50).map { it.id })

        files.clearMissing(fileId)
        assertNull(files.getById(fileId)?.missingSince)
        assertEquals(fileId, files.findByLocation("content://books/a.epub")?.id)
    }
}
