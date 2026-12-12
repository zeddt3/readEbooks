package ze.ebooks.reader.zddt3.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import ze.ebooks.reader.zddt3.core.database.entity.AnnotationEntity
import ze.ebooks.reader.zddt3.core.database.entity.BookCollectionEntity
import ze.ebooks.reader.zddt3.core.database.entity.BookEntity
import ze.ebooks.reader.zddt3.core.database.entity.BookSettingsEntity
import ze.ebooks.reader.zddt3.core.database.entity.CollectionEntity
import ze.ebooks.reader.zddt3.core.database.entity.PageHistoryEntity
import ze.ebooks.reader.zddt3.core.database.entity.ReadingProgressEntity
import ze.ebooks.reader.zddt3.core.database.entity.SyncChangeEntity

/** Reading position, one row per book (SYN-01: latest `updatedAt` wins). */
@Dao
interface ReadingProgressDao {
    @Upsert
    suspend fun upsert(progress: ReadingProgressEntity)

    @Query("SELECT * FROM reading_progress WHERE bookId = :bookId AND deleted = 0")
    suspend fun get(bookId: Long): ReadingProgressEntity?

    @Query("SELECT * FROM reading_progress WHERE bookId = :bookId AND deleted = 0")
    fun observe(bookId: Long): Flow<ReadingProgressEntity?>
}

/** ANN-01..04. Reads exclude soft-deleted rows; `annotation_fts` is kept in sync by Room triggers. */
@Dao
abstract class AnnotationDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insert(annotation: AnnotationEntity): Long

    @Update
    abstract suspend fun update(annotation: AnnotationEntity)

    /** Insert or update keyed by `uuid` (the local `id` of [annotation] is ignored). */
    @Transaction
    open suspend fun upsertByUuid(annotation: AnnotationEntity) {
        val existing = getByUuid(annotation.uuid)
        if (existing == null) insert(annotation.copy(id = 0)) else update(annotation.copy(id = existing.id))
    }

    /** Includes soft-deleted rows (needed for restore and sync). */
    @Query("SELECT * FROM annotation WHERE uuid = :uuid")
    abstract suspend fun getByUuid(uuid: String): AnnotationEntity?

    @Query("SELECT * FROM annotation WHERE bookId = :bookId AND deleted = 0 ORDER BY createdAt, id")
    abstract fun observeByBook(bookId: Long): Flow<List<AnnotationEntity>>

    /** ANN-04 app-wide list. */
    @Query("SELECT * FROM annotation WHERE deleted = 0 ORDER BY updatedAt DESC, id DESC")
    abstract fun observeAll(): Flow<List<AnnotationEntity>>

    /** ANN-04 undo window: soft delete, reversible with [restore]. */
    @Query("UPDATE annotation SET deleted = 1, updatedAt = :updatedAt WHERE uuid = :uuid")
    abstract suspend fun softDelete(uuid: String, updatedAt: Long)

    @Query("UPDATE annotation SET deleted = 0, updatedAt = :updatedAt WHERE uuid = :uuid")
    abstract suspend fun restore(uuid: String, updatedAt: Long)

    /** ANN-04 full-text search on text + note; build [match] with [FtsQuery.prefix]. */
    @Query(
        """
        SELECT annotation.* FROM annotation INNER JOIN annotation_fts ON annotation.id = annotation_fts.rowid
        WHERE annotation_fts MATCH :match AND annotation.deleted = 0
        ORDER BY annotation.updatedAt DESC
        """,
    )
    abstract fun search(match: String): Flow<List<AnnotationEntity>>
}

/** NAV-01 jump history, at most [PageHistoryEntity.MAX_PER_BOOK] entries per book. */
@Dao
abstract class PageHistoryDao {
    @Insert
    protected abstract suspend fun insertRow(entry: PageHistoryEntity): Long

    @Query(
        """
        DELETE FROM page_history WHERE bookId = :bookId AND id NOT IN (
            SELECT id FROM page_history WHERE bookId = :bookId ORDER BY createdAt DESC, id DESC LIMIT :keep)
        """,
    )
    protected abstract suspend fun trim(bookId: Long, keep: Int)

    /** Adds an entry and drops the oldest ones beyond the cap (NAV-01). */
    @Transaction
    open suspend fun push(entry: PageHistoryEntity): Long {
        val id = insertRow(entry)
        trim(entry.bookId, PageHistoryEntity.MAX_PER_BOOK)
        return id
    }

    /** Newest first. */
    @Query("SELECT * FROM page_history WHERE bookId = :bookId ORDER BY createdAt DESC, id DESC")
    abstract suspend fun history(bookId: Long): List<PageHistoryEntity>

    @Query("SELECT * FROM page_history WHERE bookId = :bookId ORDER BY createdAt DESC, id DESC")
    abstract fun observeHistory(bookId: Long): Flow<List<PageHistoryEntity>>

    @Query("DELETE FROM page_history WHERE id = :entryId")
    abstract suspend fun delete(entryId: Long)

    @Query("DELETE FROM page_history WHERE bookId = :bookId")
    abstract suspend fun clear(bookId: Long)
}

/** LIB-04 collections (n–n). Deleting a collection never deletes books. */
@Dao
abstract class CollectionDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insert(collection: CollectionEntity): Long

    @Query("UPDATE collection SET name = :name, updatedAt = :updatedAt WHERE id = :collectionId")
    abstract suspend fun rename(collectionId: Long, name: String, updatedAt: Long)

    @Query("UPDATE collection SET deleted = 1, updatedAt = :updatedAt WHERE id = :collectionId")
    protected abstract suspend fun softDeleteRow(collectionId: Long, updatedAt: Long)

    @Query("UPDATE book_collection SET deleted = 1, updatedAt = :updatedAt WHERE collectionId = :collectionId")
    protected abstract suspend fun softDeleteLinks(collectionId: Long, updatedAt: Long)

    /** Soft-deletes the collection and its links (tombstones for sync); books stay untouched. */
    @Transaction
    open suspend fun softDelete(collectionId: Long, updatedAt: Long) {
        softDeleteRow(collectionId, updatedAt)
        softDeleteLinks(collectionId, updatedAt)
    }

    @Query("SELECT * FROM collection WHERE deleted = 0 ORDER BY sortOrder, name COLLATE NOCASE")
    abstract fun observeAll(): Flow<List<CollectionEntity>>

    @Query("SELECT * FROM book_collection WHERE bookId = :bookId AND collectionId = :collectionId")
    protected abstract suspend fun getLink(bookId: Long, collectionId: Long): BookCollectionEntity?

    @Insert
    protected abstract suspend fun insertLink(link: BookCollectionEntity)

    @Query(
        "UPDATE book_collection SET deleted = :deleted, updatedAt = :updatedAt " +
            "WHERE bookId = :bookId AND collectionId = :collectionId",
    )
    protected abstract suspend fun setLinkDeleted(bookId: Long, collectionId: Long, deleted: Boolean, updatedAt: Long)

    /** Adds a book to a collection, reviving a previously removed link (same uuid). */
    @Transaction
    open suspend fun addBook(bookId: Long, collectionId: Long, updatedAt: Long) {
        if (getLink(bookId, collectionId) == null) {
            insertLink(BookCollectionEntity(bookId = bookId, collectionId = collectionId, updatedAt = updatedAt))
        } else {
            setLinkDeleted(bookId, collectionId, deleted = false, updatedAt = updatedAt)
        }
    }

    suspend fun removeBook(bookId: Long, collectionId: Long, updatedAt: Long) =
        setLinkDeleted(bookId, collectionId, deleted = true, updatedAt = updatedAt)

    @Query(
        """
        SELECT b.* FROM book b INNER JOIN book_collection bc ON bc.bookId = b.id
        WHERE bc.collectionId = :collectionId AND bc.deleted = 0 AND b.hidden = 0 AND b.deleted = 0
        ORDER BY b.title COLLATE NOCASE
        """,
    )
    abstract fun observeBooks(collectionId: Long): Flow<List<BookEntity>>

    @Query(
        """
        SELECT c.* FROM collection c INNER JOIN book_collection bc ON bc.collectionId = c.id
        WHERE bc.bookId = :bookId AND bc.deleted = 0 AND c.deleted = 0
        ORDER BY c.sortOrder, c.name COLLATE NOCASE
        """,
    )
    abstract fun observeCollectionsForBook(bookId: Long): Flow<List<CollectionEntity>>
}

/** DSP-* per-book overrides. */
@Dao
interface BookSettingsDao {
    @Upsert
    suspend fun upsert(settings: BookSettingsEntity)

    @Query("SELECT * FROM book_settings WHERE bookId = :bookId AND deleted = 0")
    suspend fun get(bookId: Long): BookSettingsEntity?

    @Query("SELECT * FROM book_settings WHERE bookId = :bookId AND deleted = 0")
    fun observe(bookId: Long): Flow<BookSettingsEntity?>
}

/** SYN-01 change log. */
@Dao
interface SyncChangeDao {
    @Insert
    suspend fun insert(change: SyncChangeEntity): Long

    /** Oldest unsynced changes first. */
    @Query("SELECT * FROM sync_change WHERE synced = 0 ORDER BY timestamp, id LIMIT :limit")
    suspend fun pending(limit: Int): List<SyncChangeEntity>

    @Query("UPDATE sync_change SET synced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<Long>)

    @Query("DELETE FROM sync_change WHERE synced = 1")
    suspend fun deleteSynced()
}
