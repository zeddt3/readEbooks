package ze.ebooks.reader.zddt3.core.testing

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class FakeProgressRepositoryTest {
    private val repo = FakeProgressRepository()

    @Test
    fun `NAV_03 observe emits null then saved locators per book`() = runTest {
        val first = TestData.locator(0.2)
        val second = TestData.locator(0.5)
        repo.observe(1).test {
            assertNull(awaitItem())
            repo.save(1, first)
            assertEquals(first, awaitItem())
            repo.save(2, second) // other book: no emission
            repo.save(1, second)
            assertEquals(second, awaitItem())
        }
        assertEquals(listOf(1L to first, 2L to second, 1L to second), repo.saves)
    }
}
