package ze.ebooks.reader.zddt3.core.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Before
import ze.ebooks.reader.zddt3.core.database.entity.BookEntity
import ze.ebooks.reader.zddt3.core.database.entity.BookFileEntity
import ze.ebooks.reader.zddt3.core.database.entity.DbBookFormat

/** In-memory [ReaderDatabase] per test (Robolectric, JUnit 4 via the vintage engine). */
abstract class DatabaseTestBase {
    protected lateinit var db: ReaderDatabase

    @Before
    fun createDb() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), ReaderDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDb() {
        db.close()
    }

    protected fun book(
        fingerprint: String,
        title: String = "Title $fingerprint",
        addedAt: Long = 1_000,
        lastOpenedAt: Long? = null,
        hidden: Boolean = false,
    ) = BookEntity(
        fingerprint = fingerprint,
        title = title,
        format = DbBookFormat.EPUB,
        addedAt = addedAt,
        lastOpenedAt = lastOpenedAt,
        hidden = hidden,
        updatedAt = addedAt,
    )

    protected fun file(bookId: Long, fileName: String, size: Long = 100) = BookFileEntity(
        bookId = bookId,
        uri = "content://books/$fileName",
        path = "Books/$fileName",
        fileName = fileName,
        size = size,
        mtime = 1,
    )

    protected suspend fun insertBook(fingerprint: String, title: String = "Title $fingerprint"): Long =
        db.bookDao().insert(book(fingerprint, title))
}
