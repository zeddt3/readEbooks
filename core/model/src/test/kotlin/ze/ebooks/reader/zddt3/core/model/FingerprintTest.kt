package ze.ebooks.reader.zddt3.core.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class FingerprintTest {
    @Test
    fun `LIB_05 accepts 40 lowercase hex characters`() {
        val hex = "da39a3ee5e6b4b0d3255bfef95601890afd80709"
        assertEquals(hex, Fingerprint(hex).hex)
        assertEquals(hex, Fingerprint(hex).toString())
    }

    @Test
    fun `LIB_05 equal digests are equal fingerprints`() {
        val hex = "0123456789abcdef0123456789abcdef01234567"
        assertEquals(Fingerprint(hex), Fingerprint(hex))
        assertNotEquals(Fingerprint(hex), Fingerprint(hex.replace('0', '1')))
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "",
            "da39a3ee5e6b4b0d3255bfef95601890afd8070", // 39 chars
            "da39a3ee5e6b4b0d3255bfef95601890afd807090", // 41 chars
            "DA39A3EE5E6B4B0D3255BFEF95601890AFD80709", // uppercase
            "za39a3ee5e6b4b0d3255bfef95601890afd80709", // non-hex
        ],
    )
    fun `LIB_05 rejects anything but 40 lowercase hex characters`(hex: String) {
        assertThrows<IllegalArgumentException> { Fingerprint(hex) }
    }
}
