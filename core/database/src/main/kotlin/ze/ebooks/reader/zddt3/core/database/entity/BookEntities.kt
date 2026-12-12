package ze.ebooks.reader.zddt3.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * One logical book, identified by its fingerprint (LIB-05). File locations live in [BookFileEntity].
 *
 * User data (status, favorite, hidden, edited metadata) lives here, so the row carries
 * `uuid`/`updatedAt`/`deleted` for backup and sync (SYN-01). `hidden` = "hide from library" (LIB-06);
 * `deleted` = sync tombstone. Neither removes progress or annotations (SYN-02).
 */
@Entity(
    tableName = "book",
    foreignKeys = [
        ForeignKey(
            entity = SeriesEntity::class,
            parentColumns = ["id"],
            childColumns = ["seriesId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["fingerprint"], unique = true),
        Index(value = ["uuid"], unique = true),
        Index(value = ["seriesId"]),
    ],
)
data class BookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uuid: String = UUID.randomUUID().toString(),
    /** 40-char lowercase SHA-1 hex (LIB-05). */
    val fingerprint: String,
    val title: String,
    val language: String? = null,
    val format: DbBookFormat,
    val seriesId: Long? = null,
    val seriesIndex: Float? = null,
    val coverPath: String? = null,
    val status: DbReadingStatus = DbReadingStatus.UNREAD,
    val favorite: Boolean = false,
    val addedAt: Long,
    val lastOpenedAt: Long? = null,
    val hidden: Boolean = false,
    val updatedAt: Long,
    val deleted: Boolean = false,
)

/**
 * A physical copy of a book (LIB-05: several files with one fingerprint = duplicates).
 * `fileName` (display name, also for SAF URIs without a path) is indexed by `book_fts` (LIB-06).
 * `missingSince` != null means the file disappeared (SYN-02).
 */
@Entity(
    tableName = "book_file",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["bookId"]), Index(value = ["uri"])],
)
data class BookFileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: Long,
    val uri: String,
    val path: String? = null,
    val fileName: String,
    val size: Long,
    val mtime: Long,
    /** Entry path inside a ZIP archive, null for plain files. */
    val archiveEntry: String? = null,
    val missingSince: Long? = null,
)

/** Normalized author (LIB-02). `name` is unique so scanners can insert-or-get. */
@Entity(tableName = "author", indices = [Index(value = ["name"], unique = true)])
data class AuthorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sortName: String,
)

/** n–n book/author link; `position` keeps the author order of the book metadata. */
@Entity(
    tableName = "book_author",
    primaryKeys = ["bookId", "authorId"],
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = AuthorEntity::class,
            parentColumns = ["id"],
            childColumns = ["authorId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["authorId"])],
)
data class BookAuthorEntity(
    val bookId: Long,
    val authorId: Long,
    @ColumnInfo(defaultValue = "0") val position: Int = 0,
)

@Entity(tableName = "series", indices = [Index(value = ["name"], unique = true)])
data class SeriesEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
)
