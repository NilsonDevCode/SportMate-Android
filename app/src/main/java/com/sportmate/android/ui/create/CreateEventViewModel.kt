package com.sportmate.android.ui.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportmate.android.domain.model.CreationAttempt
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.isMutationOutcomeUncertain
import com.sportmate.android.domain.usecase.CreateEventUseCase
import com.sportmate.android.domain.usecase.GetSportsUseCase
import com.sportmate.android.domain.usecase.SearchLocationsUseCase
import com.sportmate.android.ui.create.state.CreateEventCatalogRequest
import com.sportmate.android.ui.create.state.CreateEventCatalogState
import com.sportmate.android.ui.create.state.CreateEventLocationRequest
import com.sportmate.android.ui.create.state.CreateEventLocationState
import com.sportmate.android.ui.create.state.CreateEventResult
import com.sportmate.android.ui.create.state.CreateEventSubmission
import com.sportmate.android.ui.eventform.EventForm
import com.sportmate.android.ui.eventform.toBo
import com.sportmate.android.ui.eventform.validationError
import com.sportmate.android.ui.session.retry.RetryGate
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.time.Clock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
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
private const val STOP_TIMEOUT_MILLIS = 5_000L

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CreateEventViewModel @Inject constructor(
    private val createEvent: CreateEventUseCase,
    private val getSports: GetSportsUseCase,
    private val searchLocations: SearchLocationsUseCase,
) : ViewModel() {
    private val form = MutableStateFlow(EventForm())
    private val submission = MutableStateFlow(CreateEventSubmission())
    private val attempt = createEvent.attempt.stateIn(viewModelScope, SharingStarted.Eagerly, CreationAttempt.IDLE)
    private val currentSubmission = combine(submission, attempt) { local, remote ->
        when (remote) {
            CreationAttempt.SENDING -> local.copy(result = CreateEventResult.Submitting)
            CreationAttempt.UNCERTAIN -> local.copy(result = CreateEventResult.Uncertain)
            CreationAttempt.IDLE -> local
        }
    }
    private val catalogRequest = MutableStateFlow(CreateEventCatalogRequest())
    private val locationRequest = MutableStateFlow<CreateEventLocationRequest?>(null)
    private val retryGate = RetryGate()

    private val catalog = catalogRequest.flatMapLatest(::observeCatalog).stateIn(
        viewModelScope, SharingStarted.Eagerly, CreateEventCatalogState(catalogRequest.value),
    )
    private val locations = locationRequest.flatMapLatest { request ->
        if (request == null) flowOf(CreateEventLocationState()) else observeLocations(request)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, CreateEventLocationState())

    private val currentCatalog = combine(catalogRequest, catalog, ::resolveCatalog)
    private val currentLocations = combine(locationRequest, locations, ::resolveLocations)
    private val retryBlocked = retryGate.blocked

    val uiState: StateFlow<CreateEventUiState> = combine(
        form, currentCatalog, currentLocations, currentSubmission, retryBlocked,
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

    fun onFormChanged(fields: EventForm) {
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
        submission.value = CreateEventSubmission(result = CreateEventResult.Submitting)
        locationRequest.value = null
        viewModelScope.launch {
            try {
                val created = createEvent(event)
                submission.value = CreateEventSubmission(result = CreateEventResult.Created(created))
            } catch (cancelled: CancellationException) {
                submission.value = CreateEventSubmission(result = CreateEventResult.Uncertain)
                throw cancelled
            } catch (failure: NetworkFailure) {
                blockRetry(failure)
                submission.value = CreateEventSubmission(
                    error = failure.kind,
                    result = if (failure.kind.isMutationOutcomeUncertain()) CreateEventResult.Uncertain
                    else CreateEventResult.Idle,
                )
            }
        }
    }

    fun onAcknowledgeUncertainOutcome() {
        if (!submission.value.outcomeUncertain && attempt.value != CreationAttempt.UNCERTAIN) return
        createEvent.acknowledgeOutcome()
        submission.value = CreateEventSubmission()
    }

    fun onStartAnotherEvent() {
        if (submission.value.createdEvent == null) return
        form.value = EventForm()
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
        !it.isSubmitting && !it.outcomeUncertain && it.createdEvent == null && attempt.value == CreationAttempt.IDLE
    }

    private fun blockRetry(failure: NetworkFailure) = retryGate.block(failure)

    private fun isRetryBlocked(): Boolean = retryGate.isBlocked()
}
