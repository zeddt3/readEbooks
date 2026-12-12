package ze.ebooks.reader.zddt3.core.testing

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class MainDispatcherExtensionTest {
    @JvmField
    @RegisterExtension
    val mainDispatcher = MainDispatcherExtension()

    @Test
    fun `Dispatchers Main runs on the test dispatcher`() {
        var ran = false
        CoroutineScope(Dispatchers.Main).launch { ran = true }
        assertTrue(ran) // UnconfinedTestDispatcher runs eagerly
    }
}
