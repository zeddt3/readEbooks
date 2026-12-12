package ze.ebooks.reader.zddt3.core.common.fingerprint

import java.io.File
import java.io.FileInputStream
import java.io.RandomAccessFile
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import ze.ebooks.reader.zddt3.core.common.fingerprint.FileFingerprintTest.Companion.GOLDEN_100_KIB
import ze.ebooks.reader.zddt3.core.common.fingerprint.FileFingerprintTest.Companion.GOLDEN_300_KIB
import ze.ebooks.reader.zddt3.core.common.fingerprint.FileFingerprintTest.Companion.KIB
import ze.ebooks.reader.zddt3.core.common.fingerprint.FileFingerprintTest.Companion.pattern
import ze.ebooks.reader.zddt3.core.common.fingerprint.FileFingerprintTest.Companion.sha1Hex
import ze.ebooks.reader.zddt3.core.common.fingerprint.FileFingerprintTest.Companion.sizeBe
import ze.ebooks.reader.zddt3.core.model.Fingerprint
import ze.ebooks.reader.zddt3.core.model.ReaderError
import ze.ebooks.reader.zddt3.core.model.Res

/** LIB-05: file / descriptor entry points and error mapping. */
class FingerprinterTest {
    @TempDir
    lateinit var dir: File

    @Test
    fun `LIB_05 file entry point matches golden vectors`() = runTest {
        val fingerprinter = Fingerprinter(StandardTestDispatcher(testScheduler))
        val big = File(dir, "big.bin").apply { writeBytes(pattern(300 * KIB)) }
        val small = File(dir, "small.bin").apply { writeBytes(pattern(100 * KIB)) }

        assertEquals(Res.Ok(Fingerprint(GOLDEN_300_KIB)), fingerprinter.fingerprint(big))
        assertEquals(Res.Ok(Fingerprint(GOLDEN_100_KIB)), fingerprinter.fingerprint(small))
    }

    @Test
    fun `LIB_05 file descriptor entry point matches file entry point and keeps offset`() = runTest {
        val fingerprinter = Fingerprinter(StandardTestDispatcher(testScheduler))
        val file = File(dir, "book.bin").apply { writeBytes(pattern(300 * KIB)) }

        FileInputStream(file).use { stream ->
            assertEquals(Res.Ok(Fingerprint(GOLDEN_300_KIB)), fingerprinter.fingerprint(stream.fd))
            assertEquals(0L, stream.channel.position())
        }
    }

    @Test
    fun `LIB_05 sparse 1 GiB file is fingerprinted from head and tail`() = runTest {
        val fingerprinter = Fingerprinter(StandardTestDispatcher(testScheduler))
        val size = 1L shl 30
        val file = File(dir, "sparse.bin")
        RandomAccessFile(file, "rw").use { it.setLength(size) }

        val start = System.nanoTime()
        val result = fingerprinter.fingerprint(file)
        val elapsedMs = (System.nanoTime() - start) / 1_000_000

        val zeros = ByteArray(64 * KIB)
        assertEquals(Res.Ok(Fingerprint(sha1Hex(sizeBe(size), zeros, zeros))), result)
        assertTrue(elapsedMs < 2_000, "took $elapsedMs ms")
    }

    @Test
    fun `LIB_05 missing file maps to FileNotFound`() = runTest {
        val fingerprinter = Fingerprinter(StandardTestDispatcher(testScheduler))

        assertEquals(Res.Err(ReaderError.FileNotFound), fingerprinter.fingerprint(File(dir, "missing.epub")))
    }

    @Test
    fun `LIB_05 directory maps to an error instead of throwing`() = runTest {
        val fingerprinter = Fingerprinter(StandardTestDispatcher(testScheduler))

        assertTrue(fingerprinter.fingerprint(dir) is Res.Err)
    }
}
