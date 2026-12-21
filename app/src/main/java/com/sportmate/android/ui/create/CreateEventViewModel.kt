package com.sportmate.android.ui.create

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.usecase.CreateEventUseCase
import com.sportmate.android.domain.usecase.GetSportsUseCase
import com.sportmate.android.domain.usecase.SearchLocationsUseCase
import com.sportmate.android.ui.create.form.CreateEventForm
import com.sportmate.android.ui.create.form.toBo
import com.sportmate.android.ui.create.form.validationError
import com.sportmate.android.ui.create.state.CreateEventCatalogRequest
import com.sportmate.android.ui.create.state.CreateEventCatalogState
import com.sportmate.android.ui.create.state.CreateEventLocationRequest
import com.sportmate.android.ui.create.state.CreateEventLocationState
import com.sportmate.android.ui.create.state.CreateEventSubmission
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.time.Clock
import kotlinx.coroutines.CancellationException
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
import kotlinx.coroutines.launch

private const val FIRST_PAGE = 0
private const val NEXT_PAGE_INCREMENT = 1
private const val MIN_LOCATION_QUERY = 2
private const val NO_DELAY = 0L
private const val STOP_TIMEOUT_MILLIS = 5_000L

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CreateEventViewModel @Inject constructor(
    private val createEvent: CreateEventUseCase,
    private val getSports: GetSportsUseCase,
    private val searchLocations: SearchLocationsUseCase,
) : ViewModel() {
    private val form = MutableStateFlow(CreateEventForm())
    private val submission = MutableStateFlow(CreateEventSubmission())
    private val catalogRequest = MutableStateFlow(CreateEventCatalogRequest())
    private val locationRequest = MutableStateFlow<CreateEventLocationRequest?>(null)
    private val retryDeadline = MutableStateFlow(NO_DELAY)

    private val catalog = catalogRequest.flatMapLatest(::observeCatalog).stateIn(
        viewModelScope, SharingStarted.Eagerly, CreateEventCatalogState(catalogRequest.value),
    )
    private val locations = locationRequest.flatMapLatest { request ->
        if (request == null) flowOf(CreateEventLocationState()) else observeLocations(request)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, CreateEventLocationState())

    private val currentCatalog = combine(catalogRequest, catalog, ::resolveCatalog)
    private val currentLocations = combine(locationRequest, locations, ::resolveLocations)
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

    val uiState: StateFlow<CreateEventUiState> = combine(
        form, currentCatalog, currentLocations, submission, retryBlocked,
    ) { fields, sports, search, operation, blocked ->
        CreateEventUiState(
            form = fields,
            sports = sports.sports,
            isLoadingSports = sports.isLoading,
            sportsError = sports.error,
            locations = search.results,
            isSearchingLocations = search.isLoading,
            locationError = search.error,
            submission = operation,
            isRetryBlocked = blocked,
        )
    }.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), CreateEventUiState(),
    )

    fun onFormChanged(fields: CreateEventForm) {
        if (!canEdit()) return
        val locationChanged = fields.locationQuery != form.value.locationQuery
        if (locationChanged) locationRequest.value = null
        form.value = if (locationChanged) fields.copy(location = null) else fields
        submission.update { it.copy(validationError = null, error = null) }
    }

    fun onLocationSelected(location: LocationBo) {
        if (!canEdit() || location.localityId == null) return
        locationRequest.value = null
        form.update {
            it.copy(location = location, locationQuery = location.localityName ?: location.municipalityName)
        }
        submission.update { it.copy(validationError = null) }
    }

    fun onSearchLocations(loadMore: Boolean = false) {
        if (!canEdit() || isRetryBlocked()) return
        val query = form.value.locationQuery.trim()
        val current = resolveLocations(locationRequest.value, locations.value)
        if (query.length < MIN_LOCATION_QUERY || current.isLoading) return
        if (loadMore && current.results?.hasMore != true) return
        locationRequest.value = CreateEventLocationRequest(
            query = query,
            previous = current.results.takeIf { loadMore },
        )
    }

    fun onRetrySports() {
        if (!canEdit() || isRetryBlocked() || resolveCatalog(catalogRequest.value, catalog.value).isLoading) return
        catalogRequest.value = CreateEventCatalogRequest()
    }

    fun onSubmit() {
        if (!canEdit() || isRetryBlocked()) return
        val fields = form.value
        val error = fields.validationError(Clock.System.now())
        if (error != null) {
            submission.update { it.copy(validationError = error) }
            return
        }
        val event = fields.toBo()
        submission.value = CreateEventSubmission(isSubmitting = true)
        locationRequest.value = null
        viewModelScope.launch {
            try {
                val created = createEvent(event)
                submission.value = CreateEventSubmission(createdEvent = created)
            } catch (cancelled: CancellationException) {
                submission.value = CreateEventSubmission(outcomeUncertain = true)
                throw cancelled
            } catch (failure: NetworkFailure) {
                blockRetry(failure)
                submission.value = CreateEventSubmission(
                    error = failure.kind,
                    outcomeUncertain = isUncertain(failure.kind),
                )
            }
        }
    }

    fun onAcknowledgeUncertainOutcome() {
        if (!submission.value.outcomeUncertain) return
        submission.value = CreateEventSubmission()
    }

    fun onStartAnotherEvent() {
        if (submission.value.createdEvent == null) return
        form.value = CreateEventForm()
        locationRequest.value = null
        submission.value = CreateEventSubmission()
    }

    private fun observeCatalog(request: CreateEventCatalogRequest) = flow {
        val initial = CreateEventCatalogState(request)
        emit(initial)
        try {
            val sports = getSports()
            currentCoroutineContext().ensureActive()
            emit(initial.copy(sports = sports, isLoading = false))
        } catch (failure: NetworkFailure) {
            currentCoroutineContext().ensureActive()
            if (catalogRequest.value === request) blockRetry(failure)
            emit(initial.copy(error = failure.kind, isLoading = false))
        }
    }

    private fun observeLocations(request: CreateEventLocationRequest) = flow {
        val initial = CreateEventLocationState(request)
        emit(initial)
        try {
            val previous = request.previous
            val page = previous?.let { it.page + NEXT_PAGE_INCREMENT } ?: FIRST_PAGE
            val result = searchLocations(request.query, page)
            currentCoroutineContext().ensureActive()
            val merged = if (previous == null) result else result.copy(
                results = (previous.results + result.results).distinct(),
            )
            emit(initial.copy(results = merged, isLoading = false))
        } catch (failure: NetworkFailure) {
            currentCoroutineContext().ensureActive()
            if (locationRequest.value === request) blockRetry(failure)
            emit(initial.copy(error = failure.kind, isLoading = false))
        }
    }

    private fun resolveCatalog(request: CreateEventCatalogRequest, state: CreateEventCatalogState) =
        if (state.request === request) state else CreateEventCatalogState(request)

    private fun resolveLocations(request: CreateEventLocationRequest?, state: CreateEventLocationState) =
        if (state.request === request) state else CreateEventLocationState(request)

    private fun canEdit(): Boolean = submission.value.let {
        !it.isSubmitting && !it.outcomeUncertain && it.createdEvent == null
    }

    private fun isUncertain(kind: NetworkFailure.Kind): Boolean = when (kind) {
        NetworkFailure.Kind.OFFLINE, NetworkFailure.Kind.TIMEOUT, NetworkFailure.Kind.CONNECTION,
        NetworkFailure.Kind.SERIALIZATION, NetworkFailure.Kind.SERVER, NetworkFailure.Kind.STORAGE,
        NetworkFailure.Kind.UNEXPECTED -> true
        else -> false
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
