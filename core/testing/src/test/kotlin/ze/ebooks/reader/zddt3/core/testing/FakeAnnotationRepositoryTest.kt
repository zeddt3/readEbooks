package ze.ebooks.reader.zddt3.core.testing

import app.cash.turbine.test
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import ze.ebooks.reader.zddt3.core.model.AnnotationColor
import ze.ebooks.reader.zddt3.core.model.AnnotationType

class FakeAnnotationRepositoryTest {
    private var now = 100L
    private val repo = FakeAnnotationRepository(clock = { now })

    @Test
    fun `ANN_02 upsert inserts then replaces by uuid, ordered by position`() = runTest {
        val late = TestData.annotation(uuid = "b", start = TestData.locator(0.9))
        val early = TestData.annotation(uuid = "a", start = TestData.locator(0.1))
        repo.observe(1).test {
            assertEquals(emptyList<Any>(), awaitItem())
            repo.upsert(late)
            assertEquals(listOf("b"), awaitItem().map { it.uuid })
            repo.upsert(early)
            assertEquals(listOf("a", "b"), awaitItem().map { it.uuid })
            repo.upsert(early.copy(color = AnnotationColor.GREEN))
            assertEquals(AnnotationColor.GREEN, awaitItem().first().color)
        }
    }

    @Test
    fun `ANN_02 softDelete hides and restore brings back (Undo)`() = runTest {
        repo.upsert(TestData.annotation(uuid = "a"))
        repo.observe(1).test {
            assertEquals(1, awaitItem().size)
            now = 200
            repo.softDelete("a")
            assertEquals(emptyList<Any>(), awaitItem())
            assertTrue(repo.get("a")?.deleted == true)
            assertEquals(200L, repo.get("a")?.updatedAt)
            now = 300
            repo.restore("a")
            assertEquals(listOf("a"), awaitItem().map { it.uuid })
            assertEquals(300L, repo.get("a")?.updatedAt)
        }
        assertEquals(1, repo.all.size)
    }

    @Test
    fun `ANN_04 observe is scoped to one book and unknown uuids are ignored`() = runTest {
        repo.upsert(TestData.annotation(uuid = "a", bookId = 1))
        repo.upsert(TestData.annotation(uuid = "b", bookId = 2))
        repo.softDelete("missing")
        repo.restore("missing")
        repo.observe(2).test {
            assertEquals(listOf("b"), awaitItem().map { it.uuid })
        }
    }

    @Test
    fun `ANN_04 exportMarkdown writes non-deleted annotations of the book`() = runTest {
        repo.upsert(TestData.annotation(uuid = "a", text = "quote", note = "my note"))
        repo.upsert(TestData.annotation(uuid = "b", type = AnnotationType.BOOKMARK, start = TestData.locator(0.5)))
        repo.upsert(TestData.annotation(uuid = "c", text = "gone", start = TestData.locator(0.6)))
        repo.upsert(TestData.annotation(uuid = "d", bookId = 2, text = "other book"))
        repo.softDelete("c")

        val out = ByteArrayOutputStream()
        repo.exportMarkdown(1, out)

        val expected = "# Annotations\n\n- HIGHLIGHT: quote\n  my note\n\n- BOOKMARK: highlighted text\n"
        assertEquals(expected, out.toString(Charsets.UTF_8.name()))
    }
}
