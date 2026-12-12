package ze.ebooks.reader.zddt3.core.model

/** Supported input formats (FMT-01). DJVU is deferred past 1.0 by the default decisions. */
enum class BookFormat { EPUB, PDF, TXT, FB2, MOBI, AZW3, DOCX, ODT, DOC, RTF, DJVU, CHM }

/** Reading list status of a book (LIB-03). Default for a new book is [UNREAD]. */
enum class ReadingStatus { UNREAD, READING, FINISHED }

/** Reader colour theme (DSP-*). */
enum class Theme { DAY, NIGHT, SEPIA, CONSOLE }
