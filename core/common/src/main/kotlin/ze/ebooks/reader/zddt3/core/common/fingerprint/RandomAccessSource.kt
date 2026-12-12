package ze.ebooks.reader.zddt3.core.common.fingerprint

import java.io.EOFException
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.channels.FileChannel

/**
 * Positional, read-only access to the bytes of a file, so that [FileFingerprint] (LIB-05) only touches
 * the ranges it needs and never streams the middle of a large file.
 */
fun interface RandomAccessSource {
    /**
     * Fills `dst[0 until len]` with the bytes starting at [offset].
     *
     * @throws EOFException if fewer than [len] bytes are available at [offset].
     * @throws IOException on any other read failure.
     */
    @Throws(IOException::class)
    fun readFully(offset: Long, dst: ByteArray, len: Int)
}

/** [RandomAccessSource] over a [FileChannel] using positional reads (the channel position is not changed). */
fun FileChannel.asRandomAccessSource(): RandomAccessSource = RandomAccessSource { offset, dst, len ->
    val buffer = ByteBuffer.wrap(dst, 0, len)
    var position = offset
    while (buffer.hasRemaining()) {
        val read = read(buffer, position)
        if (read < 0) {
            throw EOFException("Short read: expected $len bytes at $offset, got ${position - offset}")
        }
        position += read
    }
}
