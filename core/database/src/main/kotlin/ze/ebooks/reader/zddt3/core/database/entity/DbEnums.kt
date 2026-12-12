package ze.ebooks.reader.zddt3.core.database.entity

/*
 * DB-layer enums, stored as TEXT (enum name) through [ze.ebooks.reader.zddt3.core.database.Converters].
 * They mirror the :core:model contract by name so the data layer can map with `valueOf(name)`.
 * Renaming a constant is a schema change and needs a migration.
 */

/** Mirrors `BookFormat` in :core:model. */
enum class DbBookFormat { EPUB, PDF, TXT, FB2, MOBI, AZW3, DOCX, ODT, DOC, RTF, DJVU, CHM }

/** LIB-03 reading status; mirrors `ReadingStatus` in :core:model. */
enum class DbReadingStatus { UNREAD, READING, FINISHED }

/** ANN-01/ANN-02 annotation kind. */
enum class DbAnnotationType { BOOKMARK, HIGHLIGHT, NOTE }

/** SYN-01 change-log operation. */
enum class DbSyncOp { UPSERT, DELETE }
