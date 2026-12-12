package ze.ebooks.reader.zddt3.feature.annotations

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** T0.1: proves the module builds, runs JUnit 5 and uses the agreed package. */
class ModuleSkeletonTest {
    @Test
    fun `T0_1 module uses the agreed package`() {
        assertEquals("ze.ebooks.reader.zddt3.feature.annotations", javaClass.packageName)
    }
}
