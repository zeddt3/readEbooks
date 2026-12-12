package ze.ebooks.reader.zddt3.core.database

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
import ze.ebooks.reader.zddt3.core.database.dao.FtsQuery
import ze.ebooks.reader.zddt3.core.database.entity.AnnotationEntity
import ze.ebooks.reader.zddt3.core.database.entity.BookSettingsEntity
import ze.ebooks.reader.zddt3.core.database.entity.CollectionEntity
import ze.ebooks.reader.zddt3.core.database.entity.DbAnnotationType
import ze.ebooks.reader.zddt3.core.database.entity.DbSyncOp
import ze.ebooks.reader.zddt3.core.database.entity.PageHistoryEntity
import ze.ebooks.reader.zddt3.core.database.entity.ReadingProgressEntity
import ze.ebooks.reader.zddt3.core.database.entity.SyncChangeEntity

@RunWith(RobolectricTestRunner::class)
class UserDataDaoTest : DatabaseTestBase() {
    private fun annotation(bookId: Long, text: String, note: String? = null, createdAt: Long = 1) = AnnotationEntity(
        bookId = bookId,
        type = DbAnnotationType.HIGHLIGHT,
        startLocator = """{"href":"ch1.xhtml","progression":0.1}""",
        text = text,
        note = note,
        createdAt = createdAt,
        updatedAt = createdAt,
    )

    @Test
    fun NAV_01_pageHistoryIsCappedAt50PerBook() = runTest {
        val a = insertBook("aa")
        val b = insertBook("bb")
        val history = db.pageHistoryDao()
        repeat(60) { i -> history.push(PageHistoryEntity(bookId = a, locator = "loc$i", createdAt = i.toLong())) }
        repeat(3) { i -> history.push(PageHistoryEntity(bookId = b, locator = "b$i", createdAt = i.toLong())) }

        val entries = history.history(a)
        assertEquals(PageHistoryEntity.MAX_PER_BOOK, entries.size)
        assertEquals("loc59", entries.first().locator)
        assertEquals("loc10", entries.last().locator)
        assertEquals(3, history.history(b).size)
    }

    @Test
    fun deletingBookCascadesToOwnedRowsOnly() = runTest {
        val id = insertBook("aa", "Doomed")
        db.bookFileDao().insert(file(id, "doomed.epub"))
        db.bookDao().setAuthors(id, listOf(AuthorName("Kept Author", "Author, Kept")))
        val collectionId = db.collectionDao().insert(CollectionEntity(name = "Kept", updatedAt = 1))
        db.collectionDao().addBook(id, collectionId, updatedAt = 1)
        db.readingProgressDao().upsert(
            ReadingProgressEntity(bookId = id, locator = "{}", progression = 0.5, updatedAt = 1),
        )
        db.annotationDao().insert(annotation(id, "highlighted words"))
        db.pageHistoryDao().push(PageHistoryEntity(bookId = id, locator = "{}", createdAt = 1))
        db.bookSettingsDao().upsert(BookSettingsEntity(bookId = id, settingsJson = "{}", updatedAt = 1))

        db.bookDao().delete(id)

        assertEquals(emptyList<Any>(), db.bookFileDao().filesByBook(id))
        assertEquals(emptyList<Any>(), db.authorDao().authorsForBook(id))
        assertNull(db.readingProgressDao().get(id))
        assertEquals(emptyList<Any>(), db.annotationDao().observeByBook(id).first())
        assertEquals(emptyList<Any>(), db.annotationDao().search("highlighted").first())
        assertEquals(emptyList<Any>(), db.pageHistoryDao().history(id))
        assertNull(db.bookSettingsDao().get(id))
        assertEquals(emptyList<Any>(), db.collectionDao().observeCollectionsForBook(id).first())
        // Shared, non-owned rows survive.
        assertNotNull(db.authorDao().findByName("Kept Author"))
        assertEquals(listOf("Kept"), db.collectionDao().observeAll().first().map { it.name })
    }

    @Test
    fun ANN_04_softDeletedAnnotationsAreFilteredAndRestorable() = runTest {
        val id = insertBook("aa")
        val dao = db.annotationDao()
        val kept = annotation(id, "kept passage", createdAt = 1)
        val removed = annotation(id, "removed passage", createdAt = 2)
        dao.insert(kept)
        dao.insert(removed)

        dao.softDelete(removed.uuid, updatedAt = 10)
        assertEquals(listOf(kept.uuid), dao.observeByBook(id).first().map { it.uuid })
        assertEquals(listOf(kept.uuid), dao.observeAll().first().map { it.uuid })
        assertEquals(listOf(kept.uuid), dao.search(FtsQuery.prefix("passage").orEmpty()).first().map { it.uuid })
        assertTrue(dao.getByUuid(removed.uuid)?.deleted == true)

        dao.restore(removed.uuid, updatedAt = 11)
        assertEquals(listOf(kept.uuid, removed.uuid), dao.observeByBook(id).first().map { it.uuid })
    }

    @Test
    fun ANN_04_ftsSearchesTextAndNoteAndFollowsUpdates() = runTest {
        val id = insertBook("aa")
        val dao = db.annotationDao()
        val a = annotation(id, "the spice must flow", note = "desert planet")
        dao.upsertByUuid(a)

        assertEquals(listOf(a.uuid), dao.search(FtsQuery.prefix("spice").orEmpty()).first().map { it.uuid })
        assertEquals(listOf(a.uuid), dao.search(FtsQuery.prefix("deser").orEmpty()).first().map { it.uuid })

        dao.upsertByUuid(a.copy(note = "ocean world", updatedAt = 5))
        assertEquals(emptyList<String>(), dao.search(FtsQuery.prefix("desert").orEmpty()).first().map { it.uuid })
        assertEquals(listOf(a.uuid), dao.search(FtsQuery.prefix("ocean").orEmpty()).first().map { it.uuid })
        assertEquals(1, dao.observeByBook(id).first().size)
    }

    @Test
    fun LIB_04_collectionsAreManyToManyAndDeletingKeepsBooks() = runTest {
        val a = insertBook("aa", "A")
        val b = insertBook("bb", "B")
        val dao = db.collectionDao()
        val c1 = dao.insert(CollectionEntity(name = "One", updatedAt = 1))
        val c2 = dao.insert(CollectionEntity(name = "Two", updatedAt = 1))
        dao.addBook(a, c1, 1)
        dao.addBook(b, c1, 1)
        dao.addBook(a, c2, 1)

        assertEquals(listOf("A", "B"), dao.observeBooks(c1).first().map { it.title })
        assertEquals(listOf("One", "Two"), dao.observeCollectionsForBook(a).first().map { it.name })

        dao.removeBook(b, c1, 2)
        assertEquals(listOf("A"), dao.observeBooks(c1).first().map { it.title })
        dao.addBook(b, c1, 3)
        assertEquals(listOf("A", "B"), dao.observeBooks(c1).first().map { it.title })

        dao.softDelete(c1, 4)
        assertEquals(listOf("Two"), dao.observeAll().first().map { it.name })
        assertEquals(listOf("Two"), dao.observeCollectionsForBook(a).first().map { it.name })
        assertNotNull(db.bookDao().getById(b))
    }

    @Test
    fun readingProgressUpsertKeepsOneRowPerBook() = runTest {
        val id = insertBook("aa")
        val dao = db.readingProgressDao()
        val first = ReadingProgressEntity(bookId = id, locator = "{\"p\":1}", progression = 0.1, updatedAt = 1)
        dao.upsert(first)
        dao.upsert(first.copy(locator = "{\"p\":2}", progression = 0.4, updatedAt = 2))

        val stored = dao.observe(id).first()
        assertEquals(0.4, stored?.progression ?: 0.0, 0.0)
        assertEquals(first.uuid, stored?.uuid)
    }

    @Test
    fun SYN_01_changeLogPendingAndMarkSynced() = runTest {
        val dao = db.syncChangeDao()
        val first = dao.insert(
            SyncChangeEntity(entity = "annotation", uuid = "u1", op = DbSyncOp.UPSERT, timestamp = 1),
        )
        dao.insert(SyncChangeEntity(entity = "annotation", uuid = "u2", op = DbSyncOp.DELETE, timestamp = 2))

        assertEquals(listOf("u1", "u2"), dao.pending(limit = 10).map { it.uuid })
        dao.markSynced(listOf(first))
        assertEquals(listOf("u2"), dao.pending(limit = 10).map { it.uuid })
        dao.deleteSynced()
        assertEquals(1, dao.pending(limit = 10).size)
    }
}
