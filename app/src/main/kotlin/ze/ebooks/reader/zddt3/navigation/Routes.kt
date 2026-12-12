package ze.ebooks.reader.zddt3.navigation

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

/*
 * Type-safe navigation destinations: exactly the 9 routes of docs/specs.md "Màn hình & điều hướng".
 * Feature modules will own their screens later; the route types stay in :app (navigation graph).
 */

/** Marker for the app's navigation destinations (lets the graph and placeholders be exhaustive). */
sealed interface AppRoute

/** First-run / lost-permission flow: pick the book folder via SAF (LIB-01). Reached from Library in T1.1. */
@Serializable
data object Onboarding : AppRoute

/** Library, the root screen (LIB-01..06). Start destination. */
@Serializable
data object Library : AppRoute

/**
 * Books filtered by one grouping (LIB-02, LIB-04).
 *
 * @param key identifier of the group within [kind] (author id, series id, collection id, folder URI…).
 */
@Serializable
data class BookList(val kind: BookListKind, val key: String) : AppRoute

/**
 * Grouping used by [BookList]. Lives in :app until the library feature/domain defines it.
 * [Keep]: navigation looks the enum serializer up by name, so R8 must not rename it.
 */
@Keep
@Serializable
enum class BookListKind { AUTHOR, SERIES, COLLECTION, FOLDER }

/** Book details (LIB-02..05). */
@Serializable
data class BookDetails(val bookId: Long) : AppRoute

/**
 * Reader (RDR, DSP, NAV, ANN).
 *
 * @param locator optional serialized `Locator` JSON to open at; null = last saved position.
 */
@Serializable
data class Reader(val bookId: Long, val locator: String? = null) : AppRoute

/** App-wide annotations (ANN-04). */
@Serializable
data object Annotations : AppRoute

/** Settings (SET-01). */
@Serializable
data object Settings : AppRoute

/** Backup / restore (BAK-01). */
@Serializable
data object Backup : AppRoute

/** About and open-source licenses. */
@Serializable
data object About : AppRoute
