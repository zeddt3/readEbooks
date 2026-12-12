package ze.ebooks.reader.zddt3.core.model

/**
 * Business result type: modules return errors as [Err] instead of throwing.
 * `CancellationException` must always be rethrown, never wrapped.
 */
sealed interface Res<out T> {
    data class Ok<T>(val value: T) : Res<T>
    data class Err(val error: ReaderError) : Res<Nothing>
}

/** Business errors surfaced to the UI (e.g. RDR error states, LIB-01 unreadable files). */
sealed interface ReaderError {
    data object FileNotFound : ReaderError
    data object PermissionDenied : ReaderError
    data object DrmProtected : ReaderError
    data object PasswordRequired : ReaderError
    data object OutOfMemory : ReaderError
    data class Corrupted(val detail: String) : ReaderError
    data class UnsupportedFormat(val mimeOrExt: String?) : ReaderError
}
