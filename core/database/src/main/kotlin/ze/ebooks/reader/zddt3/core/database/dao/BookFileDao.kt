package ze.ebooks.reader.zddt3.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import ze.ebooks.reader.zddt3.core.database.entity.BookFileEntity

/** Physical files of books (LIB-05, SYN-02). Writes refresh the owning book's `book_fts` row. */
@Dao
abstract class BookFileDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertRow(file: BookFileEntity): Long

    @Update
    protected abstract suspend fun updateRow(file: BookFileEntity)

    @Query("DELETE FROM book_file WHERE id = :fileId")
    protected abstract suspend fun deleteRow(fileId: Long)

    @Query(BookFtsSql.DELETE_ROW)
    protected abstract suspend fun deleteFtsRow(bookId: Long)

    @Query(BookFtsSql.INSERT_ROW)
    protected abstract suspend fun insertFtsRow(bookId: Long)

    private suspend fun refreshFts(bookId: Long) {
        deleteFtsRow(bookId)
        insertFtsRow(bookId)
    }

    @Transaction
    open suspend fun insert(file: BookFileEntity): Long {
        val id = insertRow(file)
        refreshFts(file.bookId)
        return id
    }

    /** Also used to re-attach a file to another book; both books are re-indexed. */
    @Transaction
    open suspend fun update(file: BookFileEntity) {
        val previousBookId = getById(file.id)?.bookId
        updateRow(file)
        refreshFts(file.bookId)
        if (previousBookId != null && previousBookId != file.bookId) refreshFts(previousBookId)
    }

    @Transaction
    open suspend fun delete(fileId: Long) {
        val bookId = getById(fileId)?.bookId ?: return
        deleteRow(fileId)
        refreshFts(bookId)
    }

    @Query("SELECT * FROM book_file WHERE id = :fileId")
    abstract suspend fun getById(fileId: Long): BookFileEntity?

    /** LIB-05: all copies of a book. */
    @Query("SELECT * FROM book_file WHERE bookId = :bookId ORDER BY id")
    abstract suspend fun filesByBook(bookId: Long): List<BookFileEntity>

    @Query("SELECT * FROM book_file WHERE bookId = :bookId ORDER BY id")
    abstract fun observeFilesByBook(bookId: Long): Flow<List<BookFileEntity>>

    /** Scanner lookup; [archiveEntry] null matches plain files. */
    @Query("SELECT * FROM book_file WHERE uri = :uri AND archiveEntry IS :archiveEntry")
    abstract suspend fun findByLocation(uri: String, archiveEntry: String? = null): BookFileEntity?

    /** SYN-02: file disappeared. Keeps the first timestamp if already missing. */
    @Query("UPDATE book_file SET missingSince = :since WHERE id = :fileId AND missingSince IS NULL")
    abstract suspend fun markMissing(fileId: Long, since: Long)

    /** SYN-02: file is back. */
    @Query("UPDATE book_file SET missingSince = NULL WHERE id = :fileId")
    abstract suspend fun clearMissing(fileId: Long)

    /** SYN-02: files missing since before [cutoff] (e.g. now − 180 days), candidates for purge. */
    @Query("SELECT * FROM book_file WHERE missingSince IS NOT NULL AND missingSince < :cutoff")
    abstract suspend fun missingBefore(cutoff: Long): List<BookFileEntity>
}
