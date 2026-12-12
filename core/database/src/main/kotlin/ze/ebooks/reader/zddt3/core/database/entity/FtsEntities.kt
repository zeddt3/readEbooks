package ze.ebooks.reader.zddt3.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.FtsOptions
import androidx.room.PrimaryKey

/**
 * LIB-06 library search over title + author names + file names.
 *
 * Standalone (not content-synced) FTS4 table: authors and file names live in other tables, so the
 * row is denormalized. `rowid` == `book.id`. It is maintained only by DAO transactions
 * (BookDao / BookFileDao run `BookFtsSql`) whenever a book, its authors or its files change.
 * unicode61 folds Unicode case; it does not strip stacked Vietnamese diacritics on SQLite < 3.27.
 */
@Fts4(tokenizer = FtsOptions.TOKENIZER_UNICODE61)
@Entity(tableName = "book_fts")
data class BookFtsEntity(
    @PrimaryKey @ColumnInfo(name = "rowid") val rowId: Long,
    val title: String,
    val authors: String,
    val fileNames: String,
)

/** ANN-04 full-text search over annotation text + note; content-synced to `annotation` by Room triggers. */
@Fts4(contentEntity = AnnotationEntity::class, tokenizer = FtsOptions.TOKENIZER_UNICODE61)
@Entity(tableName = "annotation_fts")
data class AnnotationFtsEntity(
    @PrimaryKey @ColumnInfo(name = "rowid") val rowId: Long,
    val text: String?,
    val note: String?,
)
