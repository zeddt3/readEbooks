package ze.ebooks.reader.zddt3.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import ze.ebooks.reader.zddt3.core.database.entity.AuthorEntity
import ze.ebooks.reader.zddt3.core.database.entity.BookEntity
import ze.ebooks.reader.zddt3.core.database.entity.SeriesEntity

/** LIB-02 authors. Linking books to authors goes through [BookDao.setAuthors] (keeps FTS in sync). */
@Dao
interface AuthorDao {
    @Query("SELECT * FROM author WHERE name = :name")
    suspend fun findByName(name: String): AuthorEntity?

    @Query(
        "SELECT a.* FROM author a INNER JOIN book_author ba ON ba.authorId = a.id " +
            "WHERE ba.bookId = :bookId ORDER BY ba.position",
    )
    suspend fun authorsForBook(bookId: Long): List<AuthorEntity>

    @Query(
        "SELECT a.* FROM author a INNER JOIN book_author ba ON ba.authorId = a.id " +
            "WHERE ba.bookId = :bookId ORDER BY ba.position",
    )
    fun observeAuthorsForBook(bookId: Long): Flow<List<AuthorEntity>>

    /** Authors having at least one visible book, A–Z. */
    @Query(
        """
        SELECT * FROM author WHERE id IN (
            SELECT ba.authorId FROM book_author ba INNER JOIN book b ON b.id = ba.bookId
            WHERE b.hidden = 0 AND b.deleted = 0)
        ORDER BY sortName COLLATE NOCASE
        """,
    )
    fun observeAuthorsWithBooks(): Flow<List<AuthorEntity>>

    @Query(
        "SELECT b.* FROM book b INNER JOIN book_author ba ON ba.bookId = b.id " +
            "WHERE ba.authorId = :authorId AND b.hidden = 0 AND b.deleted = 0 ORDER BY b.title COLLATE NOCASE",
    )
    fun observeBooksByAuthor(authorId: Long): Flow<List<BookEntity>>
}

/** LIB-02 series. */
@Dao
interface SeriesDao {
    /** Returns -1 when the name already exists; then use [findByName]. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(series: SeriesEntity): Long

    @Query("SELECT * FROM series WHERE name = :name")
    suspend fun findByName(name: String): SeriesEntity?

    @Query("SELECT * FROM series WHERE id = :seriesId")
    suspend fun getById(seriesId: Long): SeriesEntity?

    /** LIB-02: books of a series ordered by index in the series. */
    @Query(
        "SELECT * FROM book WHERE seriesId = :seriesId AND hidden = 0 AND deleted = 0 " +
            "ORDER BY seriesIndex IS NULL, seriesIndex, title COLLATE NOCASE",
    )
    fun observeBooksInSeries(seriesId: Long): Flow<List<BookEntity>>
}
