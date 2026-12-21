package com.sportmate.android.ui.activity.state

private const val FIRST_PAGE = 0
private const val NEXT_PAGE_INCREMENT = 1

internal data class ActivityPage<T>(
    val items: List<T>,
    val page: Int,
    val hasMore: Boolean,
)

// Identity matters: reloading the same page must start a new query.
internal class ActivityPageRequest<T>(val previous: ActivityPage<T>? = null) {
    val page: Int get() = previous?.let { it.page + NEXT_PAGE_INCREMENT } ?: FIRST_PAGE
}
