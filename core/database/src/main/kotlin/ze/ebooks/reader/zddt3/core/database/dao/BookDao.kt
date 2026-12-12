package ze.ebooks.reader.zddt3.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import ze.ebooks.reader.zddt3.core.database.entity.AuthorEntity
import ze.ebooks.reader.zddt3.core.database.entity.BookAuthorEntity
import ze.ebooks.reader.zddt3.core.database.entity.BookEntity
import ze.ebooks.reader.zddt3.core.database.entity.DbReadingStatus

/** LIB-06 library sort orders. */
enum class BookSort {
    /** Last opened first; never-opened books last (by added date). */
    RECENTLY_OPENED,

    /** Newest added first. */
    RECENTLY_ADDED,

    /** Title A–Z, case-insensitive. */
    TITLE,

    /** First author's sort name A–Z; books without author last. */
    AUTHOR,

    /** Largest file first. */
    SIZE,
}

/** Author name pair used by [BookDao.setAuthors]. */
data class AuthorName(val name: String, val sortName: String)

/**
 * Books, their author links and the `book_fts` index. Every write that changes title or authors
 * refreshes `book_fts` in the same transaction (LIB-06).
 *
 * "Visible" books = `hidden = 0 AND deleted = 0`.
 */
@Dao
abstract class BookDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertRow(book: BookEntity): Long

    @Update
    protected abstract suspend fun updateRow(book: BookEntity)

    @Query("DELETE FROM book WHERE id = :bookId")
    protected abstract suspend fun deleteRow(bookId: Long)

    @Query(BookFtsSql.DELETE_ROW)
    protected abstract suspend fun deleteFtsRow(bookId: Long)

    @Query(BookFtsSql.INSERT_ROW)
    protected abstract suspend fun insertFtsRow(bookId: Long)

    /** Rebuilds the `book_fts` row of [bookId]. */
    @Transaction
    open suspend fun refreshFts(bookId: Long) {
        deleteFtsRow(bookId)
        insertFtsRow(bookId)
    }

    /**
     * Inserts a book and indexes it. Throws `SQLiteConstraintException` when the fingerprint
     * already exists (LIB-05: one row per logical book); use [findByFingerprint] first.
     */
    @Transaction
    open suspend fun insert(book: BookEntity): Long {
        val id = insertRow(book)
        refreshFts(id)
        return id
    }

    @Transaction
    open suspend fun update(book: BookEntity) {
        updateRow(book)
        refreshFts(book.id)
    }

    /** Hard delete; cascades to files, links, progress, annotations, history and settings. */
    @Transaction
    open suspend fun delete(bookId: Long) {
        deleteRow(bookId)
        deleteFtsRow(bookId)
    }

    @Query("SELECT * FROM book WHERE id = :bookId")
    abstract suspend fun getById(bookId: Long): BookEntity?

    @Query("SELECT * FROM book WHERE id = :bookId")
    abstract fun observeById(bookId: Long): Flow<BookEntity?>

    /** LIB-05 / SYN-02: re-attach a file to existing data by fingerprint (includes hidden/deleted rows). */
    @Query("SELECT * FROM book WHERE fingerprint = :fingerprint")
    abstract suspend fun findByFingerprint(fingerprint: String): BookEntity?

    /** LIB-06: visible books in the requested order. */
    fun observeLibrary(sort: BookSort): Flow<List<BookEntity>> = when (sort) {
        BookSort.RECENTLY_OPENED -> observeByRecentlyOpened()
        BookSort.RECENTLY_ADDED -> observeByRecentlyAdded()
        BookSort.TITLE -> observeByTitle()
        BookSort.AUTHOR -> observeByAuthor()
        BookSort.SIZE -> observeBySize()
    }

    @Query(
        "SELECT * FROM book WHERE hidden = 0 AND deleted = 0 " +
            "ORDER BY lastOpenedAt IS NULL, lastOpenedAt DESC, addedAt DESC, id DESC",
    )
    protected abstract fun observeByRecentlyOpened(): Flow<List<BookEntity>>

    @Query("SELECT * FROM book WHERE hidden = 0 AND deleted = 0 ORDER BY addedAt DESC, id DESC")
    protected abstract fun observeByRecentlyAdded(): Flow<List<BookEntity>>

    @Query("SELECT * FROM book WHERE hidden = 0 AND deleted = 0 ORDER BY title COLLATE NOCASE ASC, id ASC")
    protected abstract fun observeByTitle(): Flow<List<BookEntity>>

    @Query(
        """
        SELECT * FROM book WHERE hidden = 0 AND deleted = 0
        ORDER BY (SELECT a.sortName FROM book_author ba INNER JOIN author a ON a.id = ba.authorId
                  WHERE ba.bookId = book.id ORDER BY ba.position LIMIT 1) IS NULL,
                 (SELECT a.sortName FROM book_author ba INNER JOIN author a ON a.id = ba.authorId
                  WHERE ba.bookId = book.id ORDER BY ba.position LIMIT 1) COLLATE NOCASE ASC,
                 title COLLATE NOCASE ASC, id ASC
        """,
    )
    protected abstract fun observeByAuthor(): Flow<List<BookEntity>>

    @Query(
        "SELECT * FROM book WHERE hidden = 0 AND deleted = 0 " +
            "ORDER BY (SELECT MAX(f.size) FROM book_file f WHERE f.bookId = book.id) DESC, id ASC",
    )
    protected abstract fun observeBySize(): Flow<List<BookEntity>>

    /**
     * LIB-06 full-text search on title, authors and file names; [match] is an FTS4 MATCH expression,
     * build it with [FtsQuery.prefix].
     */
    @Query(
        """
        SELECT book.* FROM book INNER JOIN book_fts ON book.id = book_fts.rowid
        WHERE book_fts MATCH :match AND book.hidden = 0 AND book.deleted = 0
        ORDER BY book.title COLLATE NOCASE ASC
        """,
    )
    abstract fun search(match: String): Flow<List<BookEntity>>

    /** LIB-03. */
    @Query("UPDATE book SET status = :status, updatedAt = :updatedAt WHERE id = :bookId")
    abstract suspend fun setStatus(bookId: Long, status: DbReadingStatus, updatedAt: Long)

    /** LIB-03: favorite is independent of status. */
    @Query("UPDATE book SET favorite = :favorite, updatedAt = :updatedAt WHERE id = :bookId")
    abstract suspend fun setFavorite(bookId: Long, favorite: Boolean, updatedAt: Long)

    /** LIB-06 "hide from library": keeps all data. */
    @Query("UPDATE book SET hidden = :hidden, updatedAt = :updatedAt WHERE id = :bookId")
    abstract suspend fun setHidden(bookId: Long, hidden: Boolean, updatedAt: Long)

    @Query("UPDATE book SET lastOpenedAt = :openedAt, updatedAt = :openedAt WHERE id = :bookId")
    abstract suspend fun markOpened(bookId: Long, openedAt: Long)

    /** Sync tombstone. */
    @Query("UPDATE book SET deleted = 1, updatedAt = :updatedAt WHERE id = :bookId")
    abstract suspend fun softDelete(bookId: Long, updatedAt: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun insertAuthorIgnore(author: AuthorEntity): Long

    @Query("SELECT id FROM author WHERE name = :name")
    protected abstract suspend fun findAuthorId(name: String): Long?

    @Query("DELETE FROM book_author WHERE bookId = :bookId")
    protected abstract suspend fun deleteAuthorLinks(bookId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun insertAuthorLink(link: BookAuthorEntity)

    /**
     * Replaces the authors of a book (LIB-02), creating missing authors, keeping list order,
     * and refreshes `book_fts`. Names are expected already normalized.
     */
    @Transaction
    open suspend fun setAuthors(bookId: Long, authors: List<AuthorName>) {
        deleteAuthorLinks(bookId)
        authors.forEachIndexed { index, author ->
            insertAuthorIgnore(AuthorEntity(name = author.name, sortName = author.sortName))
            val authorId = findAuthorId(author.name) ?: return@forEachIndexed
            insertAuthorLink(BookAuthorEntity(bookId = bookId, authorId = authorId, position = index))
        }
        refreshFts(bookId)
    }
}
