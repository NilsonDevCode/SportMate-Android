package com.sportmate.android.ui.activity.state

import com.sportmate.android.domain.model.NetworkFailure

internal data class ActivityPageResult<T>(
    val request: ActivityPageRequest<T>? = null,
    val page: ActivityPage<T>? = request?.previous,
    val isLoading: Boolean = true,
    val error: NetworkFailure.Kind? = null,
) {
    val canLoadMore: Boolean get() = !isLoading && page?.hasMore == true
}

internal fun <T> ActivityPageResult<T>.resolve(current: ActivityPageRequest<T>?): ActivityPageResult<T> =
    if (request === current) this else ActivityPageResult(current)

internal fun <T> ActivityPageResult<T>.toCollection(visible: List<T>): ActivityCollection<T> = ActivityCollection(
    items = visible,
    isLoading = isLoading && page == null,
    isLoadingMore = isLoading && page != null,
    hasMore = page?.hasMore == true,
    error = error,
)
