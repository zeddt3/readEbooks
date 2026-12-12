package ze.ebooks.reader.zddt3.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/** LIB-04 custom collection. */
@Entity(tableName = "collection", indices = [Index(value = ["uuid"], unique = true)])
data class CollectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uuid: String = UUID.randomUUID().toString(),
    val name: String,
    val sortOrder: Int = 0,
    val updatedAt: Long,
    val deleted: Boolean = false,
)

/** LIB-04 n–n link. Removing a book from a collection is a soft delete (tombstone for sync). */
@Entity(
    tableName = "book_collection",
    primaryKeys = ["bookId", "collectionId"],
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = CollectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["collectionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["collectionId"]), Index(value = ["uuid"], unique = true)],
)
data class BookCollectionEntity(
    val bookId: Long,
    val collectionId: Long,
    val uuid: String = UUID.randomUUID().toString(),
    val updatedAt: Long,
    val deleted: Boolean = false,
)

/** One row per book; `locator` is a Readium-style Locator serialized as JSON. */
@Entity(
    tableName = "reading_progress",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["uuid"], unique = true)],
)
data class ReadingProgressEntity(
    @PrimaryKey val bookId: Long,
    val uuid: String = UUID.randomUUID().toString(),
    val locator: String,
    /** 0..1 over the whole book. */
    val progression: Double,
    val updatedAt: Long,
    val deleted: Boolean = false,
)

/**
 * ANN-01..04. `id` is the local rowid (needed by the content-synced `annotation_fts`);
 * `uuid` is the stable identity used by repositories, backup and sync.
 * Locators are JSON. `chapter` and `title` come from ANN-01 (bookmark chapter / user title).
 */
@Entity(
    tableName = "annotation",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["uuid"], unique = true), Index(value = ["bookId"])],
)
data class AnnotationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uuid: String = UUID.randomUUID().toString(),
    val bookId: Long,
    val type: DbAnnotationType,
    val startLocator: String,
    val endLocator: String? = null,
    val text: String? = null,
    val contextBefore: String? = null,
    val contextAfter: String? = null,
    /** ARGB color (ANN-03); null = default. */
    val color: Int? = null,
    val note: String? = null,
    val chapter: String? = null,
    val title: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val deleted: Boolean = false,
)

/** NAV-01 jump history, capped at [MAX_PER_BOOK] rows per book. Device-local, not synced. */
@Entity(
    tableName = "page_history",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["bookId", "createdAt"])],
)
data class PageHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: Long,
    val locator: String,
    val createdAt: Long,
) {
    companion object {
        const val MAX_PER_BOOK = 50
    }
}

/** DSP-* per-book display overrides as JSON. */
@Entity(
    tableName = "book_settings",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["uuid"], unique = true)],
)
data class BookSettingsEntity(
    @PrimaryKey val bookId: Long,
    val uuid: String = UUID.randomUUID().toString(),
    val settingsJson: String,
    val updatedAt: Long,
    val deleted: Boolean = false,
)

/** SYN-01 change log: one row per local change of a user-data row, identified by `entity` + `uuid`. */
@Entity(tableName = "sync_change", indices = [Index(value = ["synced", "timestamp"])])
data class SyncChangeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Table name of the changed row, e.g. "annotation". */
    val entity: String,
    val uuid: String,
    val op: DbSyncOp,
    /** JSON snapshot of the row; null for deletes. */
    val payload: String? = null,
    val timestamp: Long,
    val synced: Boolean = false,
)
