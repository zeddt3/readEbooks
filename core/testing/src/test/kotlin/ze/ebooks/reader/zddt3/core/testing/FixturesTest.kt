package ze.ebooks.reader.zddt3.core.testing

import java.io.ByteArrayInputStream
import java.nio.charset.Charset
import java.text.Normalizer
import java.util.zip.ZipException
import java.util.zip.ZipInputStream
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

/** T0.6: the committed fixtures (docs/specs.md "Dữ liệu test (fixtures)") are on the classpath and sane. */
class FixturesTest {
    private fun bytes(name: String): ByteArray {
        val stream = javaClass.getResourceAsStream("/fixtures/$name")
        assertNotNull(stream, "fixture $name missing; run ./gradlew :core:testing:generateFixtures")
        return requireNotNull(stream).use { it.readBytes() }
    }

    private fun zipEntryNames(data: ByteArray): List<String> = ZipInputStream(ByteArrayInputStream(data)).use { zip ->
        generateSequence { zip.nextEntry }.map { it.name }.toList()
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "tiny.epub", "truncated.epub", "vi-cp1258.txt", "vi-utf16.txt",
            "small.pdf", "sample.fb2", "sample.docx", "sample.odt",
        ],
    )
    fun `T0_6 committed fixture exists and is not empty`(name: String) {
        assertTrue(bytes(name).isNotEmpty(), "$name is empty")
    }

    @Test
    fun `T0_6 committed fixtures stay under 1 MB in total`() {
        val total = listOf(
            "tiny.epub",
            "truncated.epub",
            "vi-cp1258.txt",
            "vi-utf16.txt",
            "small.pdf",
            "sample.fb2",
            "sample.docx",
            "sample.odt",
        ).sumOf { bytes(it).size }
        assertTrue(total < 1_000_000, "committed fixtures are $total bytes")
    }

    @Test
    fun `AT_07 tiny epub is a zip with stored mimetype first`() {
        val data = bytes("tiny.epub")
        val names = zipEntryNames(data)
        assertEquals("mimetype", names.first())
        // Stored (uncompressed) mimetype: its content follows the 30-byte local header + 8-byte name.
        assertEquals("application/epub+zip", String(data, 38, 20, Charsets.US_ASCII))
        assertTrue(names.containsAll(listOf("OEBPS/chapter1.xhtml", "OEBPS/chapter2.xhtml", "OEBPS/chapter3.xhtml")))
        assertTrue("OEBPS/images/river.png" in names)
    }

    @Test
    fun `AT_07 truncated epub is the first 60 percent of tiny epub`() {
        val tiny = bytes("tiny.epub")
        val truncated = bytes("truncated.epub")
        assertTrue(truncated.size < tiny.size)
        assertEquals((tiny.size * 0.6).toInt(), truncated.size)
        assertTrue(tiny.copyOf(truncated.size).contentEquals(truncated))
        assertThrows<ZipException> { java.util.zip.ZipFile(writeTemp(truncated)).use { } }
    }

    @Test
    fun `AT_08 vi utf16 decodes as UTF-16 with all three chapters`() {
        val text = String(bytes("vi-utf16.txt"), Charsets.UTF_16)
        (1..3).forEach { assertTrue("Chương $it" in text, "missing Chương $it") }
        assertTrue("người" in text)
    }

    @Test
    fun `AT_08 vi cp1258 decodes to the same text as the UTF-16 file`() {
        val cp1258 = String(bytes("vi-cp1258.txt"), Charset.forName("windows-1258"))
        val utf16 = String(bytes("vi-utf16.txt"), Charsets.UTF_16)
        assertEquals(utf16, Normalizer.normalize(cp1258, Normalizer.Form.NFC))
    }

    @Test
    fun `T0_6 small pdf has a pdf header and an outline`() {
        val text = String(bytes("small.pdf"), Charsets.ISO_8859_1)
        assertTrue(text.startsWith("%PDF-"))
        assertTrue("/Outlines" in text)
        assertEquals(10, Regex("/Type /Page[^s]").findAll(text).count())
    }

    @Test
    fun `T0_6 office fixtures are zips with their main parts`() {
        assertTrue(zipEntryNames(bytes("sample.docx")).containsAll(listOf("word/document.xml", "word/footnotes.xml")))
        val odt = zipEntryNames(bytes("sample.odt"))
        assertEquals("mimetype", odt.first())
        assertTrue("content.xml" in odt)
    }

    @Test
    fun `T0_6 sample fb2 is FictionBook with an embedded image`() {
        val xml = String(bytes("sample.fb2"), Charsets.UTF_8)
        assertTrue("<FictionBook" in xml && "<title-info>" in xml)
        assertTrue("<binary id=\"river.png\" content-type=\"image/png\">" in xml)
        assertTrue("type=\"note\"" in xml)
    }

    private fun writeTemp(data: ByteArray): java.io.File = java.io.File.createTempFile("truncated", ".epub").apply {
        deleteOnExit()
        writeBytes(data)
    }
}
