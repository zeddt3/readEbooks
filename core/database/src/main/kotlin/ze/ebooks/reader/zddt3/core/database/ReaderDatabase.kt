package ze.ebooks.reader.zddt3.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ze.ebooks.reader.zddt3.core.database.dao.AnnotationDao
import ze.ebooks.reader.zddt3.core.database.dao.AuthorDao
import ze.ebooks.reader.zddt3.core.database.dao.BookDao
import ze.ebooks.reader.zddt3.core.database.dao.BookFileDao
import ze.ebooks.reader.zddt3.core.database.dao.BookSettingsDao
import ze.ebooks.reader.zddt3.core.database.dao.CollectionDao
import ze.ebooks.reader.zddt3.core.database.dao.PageHistoryDao
import ze.ebooks.reader.zddt3.core.database.dao.ReadingProgressDao
import ze.ebooks.reader.zddt3.core.database.dao.SeriesDao
import ze.ebooks.reader.zddt3.core.database.dao.SyncChangeDao
import ze.ebooks.reader.zddt3.core.database.entity.AnnotationEntity
import ze.ebooks.reader.zddt3.core.database.entity.AnnotationFtsEntity
import ze.ebooks.reader.zddt3.core.database.entity.AuthorEntity
import ze.ebooks.reader.zddt3.core.database.entity.BookAuthorEntity
import ze.ebooks.reader.zddt3.core.database.entity.BookCollectionEntity
import ze.ebooks.reader.zddt3.core.database.entity.BookEntity
import ze.ebooks.reader.zddt3.core.database.entity.BookFileEntity
import ze.ebooks.reader.zddt3.core.database.entity.BookFtsEntity
import ze.ebooks.reader.zddt3.core.database.entity.BookSettingsEntity
import ze.ebooks.reader.zddt3.core.database.entity.CollectionEntity
import ze.ebooks.reader.zddt3.core.database.entity.PageHistoryEntity
import ze.ebooks.reader.zddt3.core.database.entity.ReadingProgressEntity
import ze.ebooks.reader.zddt3.core.database.entity.SeriesEntity
import ze.ebooks.reader.zddt3.core.database.entity.SyncChangeEntity

/** Room database, schema per docs/specs.md "Mô hình dữ liệu". Schemas are exported to `schemas/`. */
@Database(
    entities = [
        BookEntity::class,
        BookFileEntity::class,
        AuthorEntity::class,
        BookAuthorEntity::class,
        SeriesEntity::class,
        CollectionEntity::class,
        BookCollectionEntity::class,
        ReadingProgressEntity::class,
        AnnotationEntity::class,
        PageHistoryEntity::class,
        BookSettingsEntity::class,
        BookFtsEntity::class,
        AnnotationFtsEntity::class,
        SyncChangeEntity::class,
    ],
    version = ReaderDatabase.VERSION,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class ReaderDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun bookFileDao(): BookFileDao
    abstract fun authorDao(): AuthorDao
    abstract fun seriesDao(): SeriesDao
    abstract fun collectionDao(): CollectionDao
    abstract fun readingProgressDao(): ReadingProgressDao
    abstract fun annotationDao(): AnnotationDao
    abstract fun pageHistoryDao(): PageHistoryDao
    abstract fun bookSettingsDao(): BookSettingsDao
    abstract fun syncChangeDao(): SyncChangeDao

    companion object {
        const val VERSION = 1
        const val NAME = "reader.db"
    }
}
