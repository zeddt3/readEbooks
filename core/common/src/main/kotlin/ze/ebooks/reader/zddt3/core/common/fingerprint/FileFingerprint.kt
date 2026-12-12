package ze.ebooks.reader.zddt3.core.common.fingerprint

import java.io.IOException
import java.security.MessageDigest
import ze.ebooks.reader.zddt3.core.model.Fingerprint

/**
 * The fixed LIB-05 fingerprint algorithm (specs "Hợp đồng code" → "Fingerprint (LIB-05)").
 * User data (progress, annotations, duplicates) is keyed on its output: NEVER change it.
 *
 * SHA-1 over the byte sequence:
 * - file size as 8 bytes big-endian, then
 * - if `size < 128 KiB` ([SMALL_FILE_LIMIT], strictly smaller, the literal reading of the spec):
 *   the whole file;
 * - otherwise: the first 64 KiB followed by the last 64 KiB ([CHUNK_SIZE] each, never overlapping).
 *
 * A file of exactly 128 KiB takes the two-chunk branch, which hashes exactly the same bytes as the
 * whole-file branch would, so the boundary choice cannot change any digest.
 *
 * The result is 40 lowercase hex characters, as required by [Fingerprint].
 * Entries inside ZIP archives (`BookSource.ZipEntry`) are not handled here (T2.6).
 */
object FileFingerprint {
    /** Size of each of the head and tail chunks: 64 KiB. */
    const val CHUNK_SIZE: Int = 64 * 1024

    /** Files strictly smaller than this (128 KiB) are hashed whole. */
    const val SMALL_FILE_LIMIT: Long = 2L * CHUNK_SIZE

    private const val SIZE_BYTES = Long.SIZE_BYTES
    private const val BYTE_MASK = 0xFF
    private const val NIBBLE_BITS = 4
    private const val NIBBLE_MASK = 0x0F
    private val HEX_DIGITS = "0123456789abcdef".toCharArray()

    /**
     * Computes the LIB-05 fingerprint of a file of [size] bytes readable through [source].
     * Reads at most 2 × 64 KiB regardless of [size].
     *
     * @throws IllegalArgumentException if [size] is negative.
     * @throws IOException if [source] fails or ends early (e.g. the file shrank).
     */
    @Throws(IOException::class)
    fun compute(size: Long, source: RandomAccessSource): Fingerprint {
        require(size >= 0) { "File size must not be negative, was $size" }
        val digest = MessageDigest.getInstance("SHA-1")
        digest.update(sizeBigEndian(size))
        if (size < SMALL_FILE_LIMIT) {
            val whole = ByteArray(size.toInt())
            if (whole.isNotEmpty()) source.readFully(0L, whole, whole.size)
            digest.update(whole)
        } else {
            val chunk = ByteArray(CHUNK_SIZE)
            source.readFully(0L, chunk, CHUNK_SIZE)
            digest.update(chunk)
            source.readFully(size - CHUNK_SIZE, chunk, CHUNK_SIZE)
            digest.update(chunk)
        }
        return Fingerprint(digest.digest().toLowerHex())
    }

    private fun sizeBigEndian(size: Long): ByteArray =
        ByteArray(SIZE_BYTES) { i -> (size ushr (Byte.SIZE_BITS * (SIZE_BYTES - 1 - i))).toByte() }

    private fun ByteArray.toLowerHex(): String {
        val out = CharArray(size * 2)
        forEachIndexed { i, byte ->
            val v = byte.toInt() and BYTE_MASK
            out[i * 2] = HEX_DIGITS[v ushr NIBBLE_BITS]
            out[i * 2 + 1] = HEX_DIGITS[v and NIBBLE_MASK]
        }
        return String(out)
    }
}
