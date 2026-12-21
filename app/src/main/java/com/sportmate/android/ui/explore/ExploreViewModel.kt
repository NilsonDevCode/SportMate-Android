package com.sportmate.android.ui.explore

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportmate.android.domain.model.EventFilterBo
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.usecase.GetEventsUseCase
import com.sportmate.android.domain.usecase.GetSportsUseCase
import com.sportmate.android.domain.usecase.SearchLocationsUseCase
import com.sportmate.android.ui.explore.filter.ExploreFilters
import com.sportmate.android.ui.explore.state.ExploreEventRequest
import com.sportmate.android.ui.explore.state.ExploreEventState
import com.sportmate.android.ui.explore.state.ExploreFormState
import com.sportmate.android.ui.explore.state.ExploreLocationRequest
import com.sportmate.android.ui.explore.state.ExploreLocationState
import com.sportmate.android.ui.explore.state.forRequest
import com.sportmate.android.ui.explore.state.toUiState
import com.sportmate.android.ui.explore.state.withPrevious
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

private const val FIRST_PAGE = 0
private const val NEXT_PAGE_INCREMENT = 1
private const val MIN_LOCATION_QUERY = 2
private const val NO_DELAY = 0L
private const val STOP_TIMEOUT_MILLIS = 5_000L

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val getEvents: GetEventsUseCase,
    private val getSports: GetSportsUseCase,
    private val searchLocations: SearchLocationsUseCase,
) : ViewModel() {

    private val form = MutableStateFlow(ExploreFormState())
    private val eventRequest = MutableStateFlow(ExploreEventRequest(EventFilterBo()))
    private val locationRequest = MutableStateFlow<ExploreLocationRequest?>(null)
    private val retryDeadline = MutableStateFlow(NO_DELAY)

    private val events = eventRequest
        .flatMapLatest(::observeEvents)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ExploreEventState(eventRequest.value),
        )

    private val locations = locationRequest
        .flatMapLatest { request ->
            if (request == null) flowOf(ExploreLocationState())
            else observeLocations(request)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ExploreLocationState(),
        )

    private val currentEvents = combine(eventRequest, events) { request, state ->
        state.forRequest(request)
    }

    private val currentLocations = combine(locationRequest, locations) { request, state ->
        state.forRequest(request)
    }

    private val retryBlocked = retryDeadline.flatMapLatest { deadline ->
        flow {
            val remaining = remainingMillis(deadline)
            emit(remaining > NO_DELAY)
            if (remaining > NO_DELAY) {
                delay(remaining)
                emit(false)
            }
        }
    }

    val uiState: StateFlow<ExploreUiState> = combine(
        form,
        currentEvents,
        currentLocations,
        retryBlocked,
    ) { fields, eventState, locationState, blocked ->
        fields.toUiState(eventState, locationState, blocked)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = ExploreUiState(),
    )

    fun onFiltersChanged(filters: ExploreFilters) {
        val locationChanged = filters.locationQuery != form.value.filters.locationQuery
        if (locationChanged) locationRequest.value = null

        form.update {
            it.copy(
                filters = if (locationChanged) filters.copy(location = null) else filters,
                validationError = null,
            )
        }
    }

    fun onLocationSelected(location: LocationBo) {
        locationRequest.value = null
        form.update {
            it.copy(
                filters = it.filters.copy(
                    location = location,
                    locationQuery = location.localityName ?: location.municipalityName,
                ),
                validationError = null,
            )
        }
    }

    fun onSearchLocations(loadMore: Boolean = false) {
        val query = form.value.filters.locationQuery.trim()
        val current = locations.value.forRequest(locationRequest.value)
        if (query.length < MIN_LOCATION_QUERY || current.isSearching || isRetryBlocked()) return

        val previous = current.results
        if (loadMore && previous?.hasMore != true) return

        locationRequest.value = ExploreLocationRequest(query, previous, loadMore)
    }

    fun onApply() {
        if (isRetryBlocked()) return
        val filters = form.value.filters
        val error = filters.validationError()
        form.update { it.copy(validationError = error) }
        if (error == null) loadEvents(filters.toBo())
    }

    fun onClear() {
        if (isRetryBlocked()) return
        locationRequest.value = null
        form.value = ExploreFormState()
        loadEvents(EventFilterBo())
    }

    fun onRetry() {
        val current = events.value.forRequest(eventRequest.value)
        if (isRetryBlocked() || current.isLoading) return
        loadEvents(eventRequest.value.filters)
    }

    fun onLoadMore() {
        val current = events.value.forRequest(eventRequest.value)
        val page = current.page ?: return
        if (!page.hasMore || current.isLoading || current.isLoadingMore || isRetryBlocked()) return

        eventRequest.value = ExploreEventRequest(
            filters = eventRequest.value.filters,
            previous = page,
            sports = current.sports,
        )
    }

    private fun loadEvents(filters: EventFilterBo) {
        eventRequest.value = ExploreEventRequest(filters = filters, sports = events.value.sports)
    }

    private fun observeEvents(request: ExploreEventRequest) = flow {
        val previous = request.previous
        var current = ExploreEventState(request)
        emit(current)

        try {
            if (previous == null) {
                val sports = getSports()
                currentCoroutineContext().ensureActive()
                current = current.copy(sports = sports)
                emit(current)
            }

            val page = getEvents(
                filters = request.filters,
                page = previous?.let { it.page + NEXT_PAGE_INCREMENT } ?: FIRST_PAGE,
            )
            currentCoroutineContext().ensureActive()
            emit(current.copy(
                page = page.withPrevious(previous),
                isLoading = false,
                isLoadingMore = false,
            ))
        } catch (failure: NetworkFailure) {
            currentCoroutineContext().ensureActive()
            if (eventRequest.value === request) blockRetry(failure)
            emit(current.copy(
                isLoading = false,
                isLoadingMore = false,
                error = failure.kind.takeIf { previous == null },
                loadMoreError = failure.kind.takeIf { previous != null },
            ))
        }
    }

    private fun observeLocations(request: ExploreLocationRequest) = flow {
        val current = ExploreLocationState(request)
        val previous = request.previous.takeIf { request.loadMore }
        emit(current)

        try {
            val page = previous?.let { it.page + NEXT_PAGE_INCREMENT } ?: FIRST_PAGE
            val result = searchLocations(request.query, page)
            currentCoroutineContext().ensureActive()
            emit(current.copy(results = result.withPrevious(previous), isSearching = false))
        } catch (failure: NetworkFailure) {
            currentCoroutineContext().ensureActive()
            if (locationRequest.value === request) blockRetry(failure)
            emit(current.copy(isSearching = false, error = failure.kind))
        }
    }

    private fun blockRetry(failure: NetworkFailure) {
        if (failure.retryAfterMillis <= NO_DELAY) return
        val now = SystemClock.elapsedRealtime()
        val deadline = now + failure.retryAfterMillis.coerceAtMost(Long.MAX_VALUE - now)
        retryDeadline.update { maxOf(it, deadline) }
    }

    private fun remainingMillis(deadline: Long): Long =
        if (deadline == NO_DELAY) NO_DELAY
        else (deadline - SystemClock.elapsedRealtime()).coerceAtLeast(NO_DELAY)

    private fun isRetryBlocked(): Boolean = remainingMillis(retryDeadline.value) > NO_DELAY
}
