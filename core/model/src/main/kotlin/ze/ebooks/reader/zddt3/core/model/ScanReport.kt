package ze.ebooks.reader.zddt3.core.model

import kotlin.time.Duration

/** Outcome of one library scan (LIB-01), shown as scan status and used by benchmarks (1,000 files < 30 s). */
data class ScanReport(
    /** New books added to the library. */
    val added: Int,
    /** Known books whose file or metadata changed (e.g. moved file re-matched by fingerprint, LIB-05). */
    val updated: Int,
    /** Known files no longer found (`book_file.missingSince` set). */
    val missing: Int,
    /** Files that could not be read; they are still listed with an error label. */
    val errors: Int,
    val duration: Duration,
)
