package com.sportmate.android.ui.eventdetail

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportmate.android.domain.model.EventRegistrationBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.domain.usecase.CancelRegistrationUseCase
import com.sportmate.android.domain.usecase.GetEventUseCase
import com.sportmate.android.domain.usecase.GetOwnRegistrationsUseCase
import com.sportmate.android.domain.usecase.GetSportsUseCase
import com.sportmate.android.domain.usecase.ReconfirmRegistrationUseCase
import com.sportmate.android.domain.usecase.RegisterForEventUseCase
import com.sportmate.android.domain.usecase.SessionUseCase
import com.sportmate.android.ui.eventdetail.state.EventDetailAction
import com.sportmate.android.ui.eventdetail.state.EventDetailRequest
import com.sportmate.android.ui.eventdetail.state.EventDetailResult
import com.sportmate.android.ui.eventdetail.state.canPerform
import com.sportmate.android.ui.eventdetail.state.initialState
import com.sportmate.android.ui.eventdetail.state.resolve
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.time.Clock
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
private const val NO_DELAY = 0L
private const val STOP_TIMEOUT_MILLIS = 5_000L

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class EventDetailViewModel @Inject constructor(
    private val getEvent: GetEventUseCase,
    private val getSports: GetSportsUseCase,
    private val getOwnRegistrations: GetOwnRegistrationsUseCase,
    private val registerForEvent: RegisterForEventUseCase,
    private val cancelRegistration: CancelRegistrationUseCase,
    private val reconfirmRegistration: ReconfirmRegistrationUseCase,
    private val session: SessionUseCase,
) : ViewModel() {

    private val request = MutableStateFlow<EventDetailRequest?>(null)
    private val retryDeadline = MutableStateFlow(NO_DELAY)

    private val results = request.flatMapLatest { current ->
        if (current == null) flowOf(EventDetailResult()) else observeDetail(current)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = EventDetailResult(),
    )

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

    val uiState: StateFlow<EventDetailUiState> = combine(
        request,
        results,
        retryBlocked,
        session.session,
    ) { current, result, blocked, auth ->
        if (current != null && (auth as? SessionState.Authenticated)?.citizen?.id == current.citizenId) {
            val state = result.resolve(current).copy(isRetryBlocked = blocked)
            val now = Clock.System.now()
            state.copy(
                canRegister = state.canPerform(EventDetailAction.REGISTER, now),
                canCancel = state.canPerform(EventDetailAction.CANCEL, now),
                canReconfirm = state.canPerform(EventDetailAction.RECONFIRM, now),
            )
        } else {
            EventDetailUiState()
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = EventDetailUiState(),
    )

    fun onEventChanged(eventId: String) {
        val citizenId = authenticatedCitizenId() ?: return
        val current = request.value
        if (current?.eventId == eventId && current.citizenId == citizenId) return
        if (current?.action != null && results.value.resolve(current).isWorking) return
        request.value = EventDetailRequest(eventId, citizenId)
    }

    fun onRetry() {
        val current = request.value ?: return
        if (authenticatedCitizenId() != current.citizenId || isRetryBlocked()) return
        if (results.value.resolve(current).isWorking) return
        request.value = EventDetailRequest(current.eventId, current.citizenId)
    }

    fun onRegister() = submit(EventDetailAction.REGISTER)

    fun onCancelRegistration() = submit(EventDetailAction.CANCEL)

    fun onReconfirm() = submit(EventDetailAction.RECONFIRM)

    private fun submit(action: EventDetailAction) {
        val current = request.value ?: return
        if (authenticatedCitizenId() != current.citizenId || isRetryBlocked()) return
        val state = results.value.resolve(current)
        if (!state.canPerform(action, Clock.System.now())) return
        request.value = EventDetailRequest(
            eventId = current.eventId,
            citizenId = current.citizenId,
            action = action,
            revision = state.registration?.reconfirmationRevision,
            previous = state,
        )
    }

    private fun observeDetail(current: EventDetailRequest) = flow {
        emit(EventDetailResult(current, current.initialState()))
        var actionError: NetworkFailure.Kind? = null
        var completedAction: EventDetailAction? = null
        try {
            requireCitizen(current)
            if (current.action != null) {
                try {
                    performAction(current)
                    completedAction = current.action
                } catch (failure: NetworkFailure) {
                    currentCoroutineContext().ensureActive()
                    actionError = failure.kind
                    // Do not fetch immediately during Retry-After or lost authentication.
                    if (failure.retryAfterMillis > NO_DELAY || isRetryBlocked() ||
                        authenticatedCitizenId() != current.citizenId
                    ) throw failure
                }
            }
            val state = fetchDetail(current).copy(
                completedAction = completedAction,
                actionError = actionError,
            )
            currentCoroutineContext().ensureActive()
            emit(EventDetailResult(current, state))
        } catch (failure: NetworkFailure) {
            currentCoroutineContext().ensureActive()
            blockRetry(failure)
            // No actionable stale data when the authoritative read failed.
            emit(EventDetailResult(current, EventDetailUiState(
                isLoading = false,
                error = failure.kind,
                actionError = actionError,
                completedAction = completedAction,
            )))
        }
    }

    private suspend fun performAction(current: EventDetailRequest) {
        when (current.action) {
            EventDetailAction.REGISTER -> registerForEvent(current.eventId)
            EventDetailAction.CANCEL -> cancelRegistration(current.eventId)
            EventDetailAction.RECONFIRM -> reconfirmRegistration(
                current.eventId,
                current.revision ?: throw NetworkFailure(NetworkFailure.Kind.VALIDATION),
            )
            null -> Unit
        }
    }

    private suspend fun fetchDetail(current: EventDetailRequest): EventDetailUiState {
        requireCitizen(current)
        val event = getEvent(current.eventId)
        currentCoroutineContext().ensureActive()
        requireCitizen(current)
        val registration = findRegistration(current)
        requireCitizen(current)
        val sportName = getSports().firstOrNull { it.id == event.sportId }?.name
        requireCitizen(current)
        return EventDetailUiState(
            event = event,
            registration = registration,
            sportName = sportName,
            isOrganizer = event.organizerUserId == current.citizenId,
            isLoading = false,
        )
    }

    private suspend fun findRegistration(current: EventDetailRequest): EventRegistrationBo? {
        var page = FIRST_PAGE
        while (true) {
            currentCoroutineContext().ensureActive()
            requireCitizen(current)
            val result = getOwnRegistrations(page = page)
            currentCoroutineContext().ensureActive()
            if (result.page != page) throw NetworkFailure(NetworkFailure.Kind.SERIALIZATION)
            result.items.firstOrNull { it.eventId == current.eventId }?.let { return it }
            if (!result.hasMore) return null
            page += NEXT_PAGE_INCREMENT
        }
    }

    private fun authenticatedCitizenId(): String? =
        (session.session.value as? SessionState.Authenticated)?.citizen?.id

    private fun requireCitizen(current: EventDetailRequest) {
        if (authenticatedCitizenId() != current.citizenId) {
            throw NetworkFailure(NetworkFailure.Kind.UNAUTHORIZED)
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
