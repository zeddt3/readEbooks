package ze.ebooks.reader.zddt3.domain

import ze.ebooks.reader.zddt3.core.model.ReadingStatus

/**
 * Filter + sort for [LibraryRepository.observeBooks].
 *
 * Tabs map onto it (LIB-02, LIB-03): "Reading" = `status = READING`, "All" = default, "Downloads" =
 * `group = BookGroup(FOLDER, <Download folder>)`. Grouping tabs (authors, series, collections, folders) list
 * groups; opening a group (`BookList(kind, key)` route) queries its books with [group].
 */
data class LibraryQuery(
    /** LIB-06: matched against title, author and file name; blank = no filter. */
    val searchText: String = "",
    val sort: LibrarySort = LibrarySort.RECENTLY_OPENED,
    /** LIB-03: null = any status. */
    val status: ReadingStatus? = null,
    /** LIB-03: favourite is a flag independent of the status. */
    val favoritesOnly: Boolean = false,
    /** LIB-02, LIB-04: restrict to one author / series / collection / folder. */
    val group: BookGroup? = null,
)

/** LIB-06 sort orders: recently opened, recently added, title, author, size. */
enum class LibrarySort { RECENTLY_OPENED, RECENTLY_ADDED, TITLE, AUTHOR, SIZE }

/** A group of books, same `kind`/`key` pair as the `BookList(kind, key)` route. */
data class BookGroup(val kind: BookGroupKind, val key: String)

/** LIB-02, LIB-04 grouping kinds. */
enum class BookGroupKind { AUTHOR, SERIES, COLLECTION, FOLDER }
