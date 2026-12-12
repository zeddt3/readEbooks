package ze.ebooks.reader.zddt3.core.model

/**
 * Stable identity of a book (LIB-05): SHA-1 of file size (8 bytes, big-endian) + first 64 KiB + last 64 KiB,
 * or of the whole file when it is smaller than 128 KiB. The algorithm itself lives in `:core:common` (T0.7).
 *
 * [hex] must be exactly 40 lowercase hexadecimal characters, so that equal digests always compare equal.
 */
@JvmInline
value class Fingerprint(val hex: String) {
    init {
        require(hex.length == HEX_LENGTH && hex.all { it in '0'..'9' || it in 'a'..'f' }) {
            "Fingerprint must be $HEX_LENGTH lowercase hex characters (SHA-1), was \"$hex\""
        }
    }

    override fun toString(): String = hex

    private companion object {
        const val HEX_LENGTH = 40
    }
}
