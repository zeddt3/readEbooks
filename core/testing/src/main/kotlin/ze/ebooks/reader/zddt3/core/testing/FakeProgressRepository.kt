package ze.ebooks.reader.zddt3.core.testing

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import ze.ebooks.reader.zddt3.core.model.Locator
import ze.ebooks.reader.zddt3.domain.ProgressRepository

/** In-memory [ProgressRepository] (NAV-03, T1.11). Records every [save] to check debouncing by callers. */
class FakeProgressRepository : ProgressRepository {
    private val progress = MutableStateFlow<Map<Long, Locator>>(emptyMap())
    private val _saves = mutableListOf<Pair<Long, Locator>>()

    /** Every `(bookId, locator)` passed to [save], in order. */
    val saves: List<Pair<Long, Locator>> get() = _saves.toList()

    override fun observe(bookId: Long): Flow<Locator?> = progress.map { it[bookId] }.distinctUntilChanged()

    override suspend fun save(bookId: Long, locator: Locator) {
        _saves += bookId to locator
        progress.update { it + (bookId to locator) }
    }
}
