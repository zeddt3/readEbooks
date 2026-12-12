package ze.ebooks.reader.zddt3.core.common.fingerprint

import java.io.EOFException
import java.nio.ByteBuffer
import java.security.MessageDigest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import ze.ebooks.reader.zddt3.core.model.Fingerprint

/** LIB-05: the fixed fingerprint algorithm. */
class FileFingerprintTest {

    @Test
    fun `LIB_05 fixed vector matches independent SHA-1 and golden constant`() {
        val data = pattern(300 * KIB)
        val expected = sha1Hex(sizeBe(data.size.toLong()), data.head(), data.tail())

        val actual = FileFingerprint.compute(data.size.toLong(), data.asSource())

        assertEquals(expected, actual.hex)
        assertEquals(GOLDEN_300_KIB, actual.hex)
    }

    @Test
    fun `LIB_05 small file is hashed whole with size prefix`() {
        val data = pattern(100 * KIB)

        val actual = FileFingerprint.compute(data.size.toLong(), data.asSource())

        assertEquals(sha1Hex(sizeBe(data.size.toLong()), data), actual.hex)
        assertEquals(GOLDEN_100_KIB, actual.hex)
    }

    @Test
    fun `LIB_05 empty file hashes only the size prefix`() {
        val actual = FileFingerprint.compute(0L) { _, _, _ -> error("must not read an empty file") }

        assertEquals(sha1Hex(sizeBe(0L)), actual.hex)
        assertEquals(GOLDEN_EMPTY, actual.hex)
    }

    @Test
    fun `LIB_05 boundary sizes around 128 KiB hash the whole file`() {
        // 128 KiB - 1 uses the whole-file branch; exactly 128 KiB uses two non-overlapping 64 KiB chunks,
        // which are the whole file too. 128 KiB + 1 skips one middle byte.
        for (size in listOf(128 * KIB - 1, 128 * KIB)) {
            val data = pattern(size)
            val actual = FileFingerprint.compute(size.toLong(), data.asSource())
            assertEquals(sha1Hex(sizeBe(size.toLong()), data), actual.hex)
        }
        val size = 128 * KIB + 1
        val data = pattern(size)
        val expected = sha1Hex(sizeBe(size.toLong()), data.head(), data.tail())
        assertEquals(expected, FileFingerprint.compute(size.toLong(), data.asSource()).hex)
    }

    @Test
    fun `LIB_05 size is part of the digest`() {
        val a = ByteArray(10)
        val b = ByteArray(11)
        assertNotEquals(FileFingerprint.compute(10, a.asSource()), FileFingerprint.compute(11, b.asSource()))
    }

    @Test
    fun `LIB_05 simulated 1 GiB file reads only head and tail chunks`() {
        val size = 1L shl 30
        val reads = mutableListOf<LongRange>()
        val source = RandomAccessSource { offset, dst, len ->
            reads += offset until offset + len
            for (i in 0 until len) dst[i] = byteAt(offset + i)
        }

        val start = System.nanoTime()
        val actual = FileFingerprint.compute(size, source)
        val elapsedMs = (System.nanoTime() - start) / 1_000_000

        assertEquals(listOf(0L until 64L * KIB, size - 64 * KIB until size), reads)
        assertEquals(2L * 64 * KIB, reads.sumOf { it.last - it.first + 1 })
        val head = ByteArray(64 * KIB) { byteAt(it.toLong()) }
        val tail = ByteArray(64 * KIB) { byteAt(size - 64 * KIB + it) }
        assertEquals(sha1Hex(sizeBe(size), head, tail), actual.hex)
        assertTrue(elapsedMs < 2_000, "took $elapsedMs ms")
    }

    @Test
    fun `LIB_05 output is lowercase hex accepted by Fingerprint`() {
        val actual = FileFingerprint.compute(3, byteArrayOf(1, 2, 3).asSource())
        assertEquals(actual, Fingerprint(actual.hex.lowercase()))
    }

    @Test
    fun `LIB_05 short read propagates as EOFException`() {
        val data = pattern(10)
        assertThrows<EOFException> { FileFingerprint.compute(20, data.asSource()) }
    }

    companion object {
        const val KIB = 1024

        /** Golden digests (computed independently with Python hashlib). Changing them breaks user data. */
        const val GOLDEN_300_KIB = "bc74dc1150646c15b2bfa71752c041b9d838d362"
        const val GOLDEN_100_KIB = "929111b07a8386f7b09dfd57d9a3799046e1aef5"
        const val GOLDEN_EMPTY = "05fe405753166f125559e7c9ac558654f107c7e9"

        fun pattern(size: Int) = ByteArray(size) { ((it * 31 + 7) and 0xFF).toByte() }

        fun byteAt(offset: Long): Byte = ((offset * 31 + 7) and 0xFF).toByte()

        fun sizeBe(size: Long): ByteArray = ByteBuffer.allocate(8).putLong(size).array()

        fun sha1Hex(vararg parts: ByteArray): String {
            val md = MessageDigest.getInstance("SHA-1")
            parts.forEach(md::update)
            return md.digest().joinToString("") { "%02x".format(it) }
        }

        fun ByteArray.head() = copyOfRange(0, 64 * KIB)

        fun ByteArray.tail() = copyOfRange(size - 64 * KIB, size)

        fun ByteArray.asSource() = RandomAccessSource { offset, dst, len ->
            if (offset < 0 || offset + len > size) throw EOFException("out of range")
            System.arraycopy(this, offset.toInt(), dst, 0, len)
        }
    }
}
