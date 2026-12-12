package ze.ebooks.reader.zddt3.core.common.fingerprint

import android.content.ContentResolver
import android.net.Uri
import android.os.ParcelFileDescriptor
import java.io.EOFException
import java.io.File
import java.io.FileDescriptor
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.IOException
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import ze.ebooks.reader.zddt3.core.common.di.IoDispatcher
import ze.ebooks.reader.zddt3.core.model.Fingerprint
import ze.ebooks.reader.zddt3.core.model.ReaderError
import ze.ebooks.reader.zddt3.core.model.Res

/**
 * Android entry points for the LIB-05 fingerprint ([FileFingerprint]). All functions run on the injected
 * [IoDispatcher], never throw business errors (they return [Res.Err]) and rethrow [CancellationException].
 *
 * Error mapping: missing file → [ReaderError.FileNotFound]; [SecurityException] or an existing but
 * unreadable file → [ReaderError.PermissionDenied]; short reads / other I/O failures →
 * [ReaderError.Corrupted].
 *
 * The file descriptor must be seekable (a regular file); pipes or sockets yield [ReaderError.Corrupted].
 * ZIP entries (`BookSource.ZipEntry`) are out of scope here (T2.6).
 */
class Fingerprinter @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    /** Fingerprint of a local [file]. */
    suspend fun fingerprint(file: File): Res<Fingerprint> = withContext(ioDispatcher) {
        guard {
            val stream = try {
                FileInputStream(file)
            } catch (e: FileNotFoundException) {
                // FileInputStream reports both "missing" and "not readable" this way.
                return@guard Res.Err(if (file.exists()) ReaderError.PermissionDenied else ReaderError.FileNotFound)
            }
            stream.use { computeFrom(it) }
        }
    }

    /** Fingerprint of a `content://` or `file://` [uri], opened through [contentResolver] (SAF). */
    suspend fun fingerprint(contentResolver: ContentResolver, uri: Uri): Res<Fingerprint> =
        withContext(ioDispatcher) {
            guard {
                val pfd = contentResolver.openFileDescriptor(uri, READ_MODE)
                    ?: return@guard Res.Err(ReaderError.FileNotFound)
                pfd.use { FileInputStream(it.fileDescriptor).use { stream -> computeFrom(stream) } }
            }
        }

    /** Fingerprint of an open [ParcelFileDescriptor]; the caller keeps ownership and closes it. */
    suspend fun fingerprint(pfd: ParcelFileDescriptor): Res<Fingerprint> = fingerprint(pfd.fileDescriptor)

    /**
     * Fingerprint of an open [FileDescriptor]; the caller keeps ownership and closes it.
     * Uses positional reads, so the descriptor's offset is left unchanged.
     */
    suspend fun fingerprint(fd: FileDescriptor): Res<Fingerprint> = withContext(ioDispatcher) {
        // Not closing the stream: closing it would close the caller's descriptor.
        guard { computeFrom(FileInputStream(fd)) }
    }

    private suspend fun computeFrom(stream: FileInputStream): Res<Fingerprint> {
        val channel = stream.channel
        val size = channel.size()
        currentCoroutineContext().ensureActive()
        return Res.Ok(FileFingerprint.compute(size, channel.asRandomAccessSource()))
    }

    @Suppress("TooGenericExceptionCaught")
    private inline fun guard(block: () -> Res<Fingerprint>): Res<Fingerprint> = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: FileNotFoundException) {
        Res.Err(ReaderError.FileNotFound)
    } catch (e: SecurityException) {
        Res.Err(ReaderError.PermissionDenied)
    } catch (e: EOFException) {
        Res.Err(ReaderError.Corrupted("Short read while fingerprinting: ${e.message}"))
    } catch (e: IOException) {
        Res.Err(ReaderError.Corrupted("I/O error while fingerprinting: ${e.message}"))
    } catch (e: IllegalArgumentException) {
        Res.Err(ReaderError.Corrupted("Invalid file size: ${e.message}"))
    }

    private companion object {
        const val READ_MODE = "r"
    }
}
