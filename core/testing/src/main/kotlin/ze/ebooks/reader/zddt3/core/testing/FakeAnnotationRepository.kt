package ze.ebooks.reader.zddt3.core.testing

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import ze.ebooks.reader.zddt3.core.model.Annotation
import ze.ebooks.reader.zddt3.domain.AnnotationRepository
import java.io.OutputStream

/**
 * In-memory [AnnotationRepository] (ANN-01..04).
 *
 * [observe] emits non-deleted annotations of a book ordered by `startLocator.totalProgression`, then `createdAt`.
 * [softDelete]/[restore] flip `deleted` and set `updatedAt` from [clock]; unknown uuids are ignored.
 * [exportMarkdown] writes a simple deterministic format, not the final ANN-04 one.
 */
class FakeAnnotationRepository(private val clock: () -> Long = { 0L }) : AnnotationRepository {
    private val annotations = MutableStateFlow<Map<String, Annotation>>(emptyMap())

    /** Every stored annotation, including soft-deleted ones. */
    val all: List<Annotation> get() = annotations.value.values.toList()

    fun get(uuid: String): Annotation? = annotations.value[uuid]

    override fun observe(bookId: Long): Flow<List<Annotation>> = annotations
        .map { map -> map.values.filter { it.bookId == bookId && !it.deleted }.sortedWith(ORDER) }
        .distinctUntilChanged()

    override suspend fun upsert(annotation: Annotation) {
        annotations.update { it + (annotation.uuid to annotation) }
    }

    override suspend fun softDelete(uuid: String) = setDeleted(uuid, deleted = true)

    override suspend fun restore(uuid: String) = setDeleted(uuid, deleted = false)

    override suspend fun exportMarkdown(bookId: Long, out: OutputStream) {
        val items = annotations.value.values.filter { it.bookId == bookId && !it.deleted }.sortedWith(ORDER)
        val markdown = buildString {
            append("# Annotations\n")
            items.forEach { annotation ->
                append("\n- ").append(annotation.type.name)
                annotation.text?.let { append(": ").append(it) }
                append('\n')
                annotation.note?.let { append("  ").append(it).append('\n') }
            }
        }
        out.write(markdown.toByteArray(Charsets.UTF_8))
        out.flush()
    }

    private fun setDeleted(uuid: String, deleted: Boolean) {
        annotations.update { map ->
            val annotation = map[uuid] ?: return@update map
            map + (uuid to annotation.copy(deleted = deleted, updatedAt = clock()))
        }
    }

    private companion object {
        val ORDER: Comparator<Annotation> =
            compareBy<Annotation>({ it.startLocator.totalProgression }, { it.createdAt }, { it.uuid })
    }
}
