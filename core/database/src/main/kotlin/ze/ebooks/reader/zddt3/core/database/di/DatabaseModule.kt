package ze.ebooks.reader.zddt3.core.database.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import ze.ebooks.reader.zddt3.core.database.ReaderDatabase

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ReaderDatabase =
        Room.databaseBuilder(context, ReaderDatabase::class.java, ReaderDatabase.NAME).build()

    @Provides fun bookDao(db: ReaderDatabase) = db.bookDao()

    @Provides fun bookFileDao(db: ReaderDatabase) = db.bookFileDao()

    @Provides fun authorDao(db: ReaderDatabase) = db.authorDao()

    @Provides fun seriesDao(db: ReaderDatabase) = db.seriesDao()

    @Provides fun collectionDao(db: ReaderDatabase) = db.collectionDao()

    @Provides fun readingProgressDao(db: ReaderDatabase) = db.readingProgressDao()

    @Provides fun annotationDao(db: ReaderDatabase) = db.annotationDao()

    @Provides fun pageHistoryDao(db: ReaderDatabase) = db.pageHistoryDao()

    @Provides fun bookSettingsDao(db: ReaderDatabase) = db.bookSettingsDao()

    @Provides fun syncChangeDao(db: ReaderDatabase) = db.syncChangeDao()
}
