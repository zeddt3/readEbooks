package ze.ebooks.reader.zddt3.core.database.dao

import java.util.Locale

/**
 * SQL that rebuilds the denormalized `book_fts` row of one book (LIB-06): title, all author names
 * and all file names. Shared by every DAO that changes those inputs, always run inside a transaction.
 */
internal object BookFtsSql {
    const val DELETE_ROW = "DELETE FROM book_fts WHERE rowid = :bookId"

    const val INSERT_ROW = """
        INSERT INTO book_fts(rowid, title, authors, fileNames)
        SELECT b.id, b.title,
            COALESCE((SELECT group_concat(a.name, ' ') FROM book_author ba
                INNER JOIN author a ON a.id = ba.authorId WHERE ba.bookId = b.id), ''),
            COALESCE((SELECT group_concat(f.fileName, ' ') FROM book_file f WHERE f.bookId = b.id), '')
        FROM book b WHERE b.id = :bookId
    """
}

/** Builds safe FTS4 MATCH expressions from free user input. */
object FtsQuery {
    /**
     * Each word becomes a prefix term (`word*`), terms are AND-ed; FTS syntax characters are dropped,
     * so any input yields a valid expression. Words are lower-cased so "OR"/"AND"/"NOT"/"NEAR" are
     * searched as words, not operators (the unicode61 tokenizer is case-insensitive anyway).
     * Returns null when no searchable word remains.
     */
    fun prefix(raw: String): String? {
        val words = raw.lowercase(Locale.ROOT).split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotEmpty() }
        return if (words.isEmpty()) null else words.joinToString(" ") { "$it*" }
    }
}
