package ze.ebooks.reader.zddt3.core.database

import androidx.room.TypeConverter
import ze.ebooks.reader.zddt3.core.database.entity.DbAnnotationType
import ze.ebooks.reader.zddt3.core.database.entity.DbBookFormat
import ze.ebooks.reader.zddt3.core.database.entity.DbReadingStatus
import ze.ebooks.reader.zddt3.core.database.entity.DbSyncOp

/** Enums are persisted as their `name` (TEXT) so the schema stays readable and order-independent. */
internal class Converters {
    @TypeConverter fun formatToText(value: DbBookFormat): String = value.name

    @TypeConverter fun textToFormat(value: String): DbBookFormat = DbBookFormat.valueOf(value)

    @TypeConverter fun statusToText(value: DbReadingStatus): String = value.name

    @TypeConverter fun textToStatus(value: String): DbReadingStatus = DbReadingStatus.valueOf(value)

    @TypeConverter fun annotationTypeToText(value: DbAnnotationType): String = value.name

    @TypeConverter fun textToAnnotationType(value: String): DbAnnotationType = DbAnnotationType.valueOf(value)

    @TypeConverter fun syncOpToText(value: DbSyncOp): String = value.name

    @TypeConverter fun textToSyncOp(value: String): DbSyncOp = DbSyncOp.valueOf(value)
}
