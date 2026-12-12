package ze.ebooks.reader.zddt3.engine.api

import ze.ebooks.reader.zddt3.core.model.BookFormat
import ze.ebooks.reader.zddt3.core.model.Res

/** Converts any reflowable format into an internal EPUB 3 that Readium displays (FMT-01, FMT-02, RDR-04). */
interface BookConverter {
    val inputFormats: Set<BookFormat>

    /** Bumped whenever the output changes, so old cached conversions are discarded. */
    val version: Int

    suspend fun convert(input: java.io.InputStream, format: BookFormat, output: java.io.File): Res<Unit>
}
