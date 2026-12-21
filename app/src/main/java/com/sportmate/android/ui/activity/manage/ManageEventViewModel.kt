package com.sportmate.android.ui.activity.manage

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.usecase.CancelEventUseCase
import com.sportmate.android.domain.usecase.GetEventUseCase
import com.sportmate.android.domain.usecase.GetSportsUseCase
import com.sportmate.android.domain.usecase.SearchLocationsUseCase
import com.sportmate.android.domain.usecase.SessionUseCase
import com.sportmate.android.domain.usecase.UpdateEventUseCase
import com.sportmate.android.ui.activity.manage.form.ManageEventDraft
import com.sportmate.android.ui.activity.manage.form.cancellationError
import com.sportmate.android.ui.activity.manage.form.toDraft
import com.sportmate.android.ui.activity.manage.form.toUpdate
import com.sportmate.android.ui.activity.manage.form.validationError
import com.sportmate.android.ui.activity.manage.state.ManageEventAction
import com.sportmate.android.ui.activity.manage.state.ManageEventLoadRequest
import com.sportmate.android.ui.activity.manage.state.ManageEventLoadState
import com.sportmate.android.ui.activity.manage.state.ManageEventLocationRequest
import com.sportmate.android.ui.activity.manage.state.ManageEventLocationState
import com.sportmate.android.ui.activity.manage.state.ManageEventSubmission
import com.sportmate.android.ui.activity.manage.state.canManage
import com.sportmate.android.ui.activity.manage.state.requiresReload
import com.sportmate.android.ui.create.form.CreateEventForm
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
class ManageEventViewModel @Inject constructor(
    private val getEvent: GetEventUseCase,
    private val getSports: GetSportsUseCase,
    private val searchLocations: SearchLocationsUseCase,
    private val updateEvent: UpdateEventUseCase,
    private val cancelEvent: CancelEventUseCase,
    private val session: SessionUseCase,
) : ViewModel() {
    private val request = MutableStateFlow<ManageEventLoadRequest?>(null)
    private val draft = MutableStateFlow(ManageEventDraft())
    private val locationRequest = MutableStateFlow<ManageEventLocationRequest?>(null)
    private val submission = MutableStateFlow(ManageEventSubmission())
    private val retryDeadline = MutableStateFlow(NO_DELAY)

    private val loaded = request.flatMapLatest { current ->
        if (current == null) flowOf(ManageEventLoadState()) else observeEvent(current)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ManageEventLoadState())
    private val locations = locationRequest.flatMapLatest { current ->
        if (current == null) flowOf(ManageEventLocationState()) else observeLocations(current)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ManageEventLocationState())
    private val currentEvent = combine(request, loaded) { current, result -> result.resolve(current) }
    private val currentLocations = combine(locationRequest, locations) { current, result -> result.resolve(current) }
    private val editing = combine(currentEvent, currentLocations, draft, submission) { event, search, fields, operation ->
        ManageEventUiState(
            event = event.event, sports = event.sports, isLoading = event.isLoading, loadError = event.error,
            locations = search.results, isSearchingLocations = search.isLoading, locationError = search.error,
            draft = fields, submission = operation,
        )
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

    val uiState: StateFlow<ManageEventUiState> = combine(editing, session.session, retryBlocked) { state, current, blocked ->
        state.copy(
            isRetryBlocked = blocked,
            canEdit = !state.isLoading && state.submission.canEdit &&
                state.event?.canManage(current, Clock.System.now()) == true,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ManageEventUiState())

    fun onOpen(eventId: String) {
        if (submission.value.isSubmitting || request.value?.eventId == eventId) return
        reload(eventId)
    }

    fun onReload() {
        if (submission.value.isSubmitting || isRetryBlocked()) return
        request.value?.let { reload(it.eventId) }
    }

    fun onFieldsChanged(fields: CreateEventForm) {
        if (editableEvent() == null) return
        val locationChanged = fields.locationQuery != draft.value.fields.locationQuery
        if (locationChanged) locationRequest.value = null
        draft.update { it.copy(fields = if (locationChanged) fields.copy(location = null) else fields) }
        clearError()
    }

    fun onChangeReason(value: String) {
        if (editableEvent() == null) return
        draft.update { it.copy(changeReason = value) }
        clearError()
    }

    fun onCancellationReason(value: String) {
        if (editableEvent() == null) return
        draft.update { it.copy(cancellationReason = value) }
        clearError()
    }

    fun onLocationSelected(location: LocationBo) {
        if (editableEvent() == null || location.localityId == null) return
        locationRequest.value = null
        draft.update { it.copy(fields = it.fields.copy(location = location, locationQuery = location.localityName ?: location.municipalityName)) }
        clearError()
    }

    fun onSearchLocations(loadMore: Boolean = false) {
        if (editableEvent() == null || isRetryBlocked()) return
        val query = draft.value.fields.locationQuery.trim()
        val current = locations.value.resolve(locationRequest.value)
        if (query.length < MIN_LOCATION_QUERY || current.isLoading) return
        if (loadMore && current.results?.hasMore != true) return
        locationRequest.value = ManageEventLocationRequest(query, current.results.takeIf { loadMore })
    }

    fun onSave() {
        val event = editableEvent() ?: return
        if (isRetryBlocked() || submission.value.confirmCancellation) return
        val fields = draft.value
        val error = fields.validationError(event, Clock.System.now())
        if (error != null) {
            submission.update { it.copy(validationError = error) }
            return
        }
        val update = fields.toUpdate(event)
        execute(ManageEventAction.UPDATE) { updateEvent(event.id, event.revision, update) }
    }

    fun onRequestCancellation() {
        if (editableEvent() == null || isRetryBlocked()) return
        val error = draft.value.cancellationError()
        submission.update { it.copy(validationError = error, confirmCancellation = error == null) }
    }

    fun onDismissCancellation() {
        submission.update { it.copy(confirmCancellation = false) }
    }

    fun onConfirmCancellation() {
        val event = editableEvent() ?: return
        if (isRetryBlocked() || !submission.value.confirmCancellation) return
        val fields = draft.value
        val error = fields.cancellationError()
        if (error != null) {
            submission.update { it.copy(validationError = error, confirmCancellation = false) }
            return
        }
        execute(ManageEventAction.CANCEL) { cancelEvent(event.id, fields.cancellationReason.trim()) }
    }

    private fun reload(eventId: String) {
        request.value = ManageEventLoadRequest(eventId)
        locationRequest.value = null
        draft.value = ManageEventDraft()
        submission.value = ManageEventSubmission()
    }

    private fun observeEvent(current: ManageEventLoadRequest) = flow {
        val initial = ManageEventLoadState(current)
        emit(initial)
        try {
            val event = getEvent(current.eventId)
            val sports = getSports()
            currentCoroutineContext().ensureActive()
            if (request.value === current) draft.value = event.toDraft()
            emit(initial.copy(event = event, sports = sports, isLoading = false))
        } catch (failure: NetworkFailure) {
            currentCoroutineContext().ensureActive()
            if (request.value === current) blockRetry(failure)
            emit(initial.copy(error = failure.kind, isLoading = false))
        }
    }

    private fun observeLocations(current: ManageEventLocationRequest) = flow {
        val initial = ManageEventLocationState(current)
        emit(initial)
        try {
            val page = current.previous?.let { it.page + NEXT_PAGE_INCREMENT } ?: FIRST_PAGE
            val result = searchLocations(current.query, page)
            currentCoroutineContext().ensureActive()
            val merged = result.copy(results = (current.previous?.results.orEmpty() + result.results).distinct())
            emit(initial.copy(results = merged, isLoading = false))
        } catch (failure: NetworkFailure) {
            currentCoroutineContext().ensureActive()
            if (locationRequest.value === current) blockRetry(failure)
            emit(initial.copy(error = failure.kind, isLoading = false))
        }
    }

    private fun editableEvent(): EventBo? {
        if (!submission.value.canEdit) return null
        val current = loaded.value.resolve(request.value)
        if (current.isLoading) return null
        return current.event?.takeIf { it.canManage(session.session.value, Clock.System.now()) }
    }

    // Writes are not flatMapLatest queries: another intent cannot cancel/replay a mutation.
    private fun execute(action: ManageEventAction, mutation: suspend () -> EventBo) {
        submission.value = ManageEventSubmission(action = action)
        locationRequest.value = null
        viewModelScope.launch {
            try {
                submission.value = ManageEventSubmission(updatedEvent = mutation())
            } catch (cancelled: CancellationException) {
                submission.value = ManageEventSubmission(needsReload = true)
                throw cancelled
            } catch (failure: NetworkFailure) {
                blockRetry(failure)
                submission.value = ManageEventSubmission(error = failure.kind, needsReload = failure.kind.requiresReload())
            }
        }
    }

    private fun clearError() {
        submission.update { it.copy(validationError = null, error = null, confirmCancellation = false) }
    }

    private fun blockRetry(failure: NetworkFailure) {
        if (failure.retryAfterMillis <= NO_DELAY) return
        val now = SystemClock.elapsedRealtime()
        val deadline = now + failure.retryAfterMillis.coerceAtMost(Long.MAX_VALUE - now)
        retryDeadline.update { maxOf(it, deadline) }
    }

    private fun remainingMillis(deadline: Long): Long = if (deadline == NO_DELAY) NO_DELAY else
        (deadline - SystemClock.elapsedRealtime()).coerceAtLeast(NO_DELAY)

    private fun isRetryBlocked(): Boolean = remainingMillis(retryDeadline.value) > NO_DELAY
}
