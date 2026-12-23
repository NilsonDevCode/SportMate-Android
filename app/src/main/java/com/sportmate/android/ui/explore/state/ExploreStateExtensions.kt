package com.sportmate.android.ui.explore.state

import com.sportmate.android.domain.model.EventPageBo
import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.domain.model.LocationSearchBo
import com.sportmate.android.domain.model.mergeLatest
import com.sportmate.android.ui.explore.ExploreUiState

internal fun ExploreEventState.forRequest(request: ExploreEventRequest): ExploreEventState =
    if (this.request === request) this else ExploreEventState(request)

internal fun ExploreLocationState.forRequest(request: ExploreLocationRequest?): ExploreLocationState =
    if (this.request === request) this else ExploreLocationState(request)

internal fun EventPageBo.withPrevious(previous: EventPageBo?): EventPageBo =
    if (previous == null) this else copy(
        events = previous.events.mergeLatest(events) { it.id },
    )

internal fun LocationSearchBo.withPrevious(previous: LocationSearchBo?): LocationSearchBo =
    if (previous == null) this else copy(
        results = (previous.results + results).distinct(),
    )

internal fun ExploreFormState.toUiState(
    events: ExploreEventState,
    locations: ExploreLocationState,
    isRetryBlocked: Boolean,
): ExploreUiState = ExploreUiState(
    filters = filters,
    sports = events.sports,
    page = events.page,
    isLoading = events.isLoading,
    isLoadingMore = events.isLoadingMore,
    error = events.error,
    loadMoreError = events.loadMoreError,
    validationError = validationError,
    isRetryBlocked = isRetryBlocked,
    locations = locations.results,
    isSearchingLocations = locations.isSearching,
    locationError = locations.error,
    status = events.request.filters.status ?: EventStatus.PUBLISHED,
)
