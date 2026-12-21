package com.sportmate.android.ui.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.domain.model.SportBo
import com.sportmate.android.domain.usecase.GetEventUseCase
import com.sportmate.android.domain.usecase.GetOwnEventsUseCase
import com.sportmate.android.domain.usecase.GetOwnRegistrationsUseCase
import com.sportmate.android.domain.usecase.GetSportsUseCase
import com.sportmate.android.domain.usecase.SessionUseCase
import com.sportmate.android.ui.activity.state.ActivityCatalogRequest
import com.sportmate.android.ui.activity.state.ActivityPage
import com.sportmate.android.ui.activity.state.ActivityPageRequest
import com.sportmate.android.ui.activity.state.ActivityPageResult
import com.sportmate.android.ui.activity.state.ActivityRegistrationRow
import com.sportmate.android.ui.activity.state.ActivitySection
import com.sportmate.android.ui.activity.state.isHistorical
import com.sportmate.android.ui.activity.state.isOrganizerRegistration
import com.sportmate.android.ui.activity.state.mergePage
import com.sportmate.android.ui.activity.state.resolve
import com.sportmate.android.ui.activity.state.toCollection
import com.sportmate.android.ui.session.retry.RetryGate
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.time.Clock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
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

private const val OWN_PAGE_SIZE = 20
private const val REGISTRATION_PAGE_SIZE = 10
private const val DETAIL_CONCURRENCY = 4
private const val STOP_TIMEOUT_MILLIS = 5_000L

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ActivityViewModel @Inject constructor(
    private val getOwnEvents: GetOwnEventsUseCase,
    private val getOwnRegistrations: GetOwnRegistrationsUseCase,
    private val getEvent: GetEventUseCase,
    private val getSports: GetSportsUseCase,
    private val session: SessionUseCase,
) : ViewModel() {
    private val section = MutableStateFlow(ActivitySection.CREATED)
    private val ownRequest = MutableStateFlow<ActivityPageRequest<EventBo>?>(null)
    private val registrationRequest = MutableStateFlow<ActivityPageRequest<ActivityRegistrationRow>?>(null)
    private val catalogRequest = MutableStateFlow<ActivityCatalogRequest?>(null)
    private val retryGate = RetryGate()

    private val own = ownRequest.flatMapLatest { request ->
        if (request == null) flowOf(ActivityPageResult<EventBo>()) else observeOwn(request)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ActivityPageResult())

    private val registrations = registrationRequest.flatMapLatest { request ->
        if (request == null) flowOf(ActivityPageResult<ActivityRegistrationRow>()) else observeRegistrations(request)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ActivityPageResult())

    private val sports = catalogRequest.flatMapLatest { request ->
        if (request == null) flowOf(emptyMap<Long, SportBo>()) else observeSports(request)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    private val currentOwn = combine(ownRequest, own) { request, result -> result.resolve(request) }
    private val currentRegistrations = combine(registrationRequest, registrations) { request, result -> result.resolve(request) }
    private val currentPages = combine(currentOwn, currentRegistrations) { events, rows -> events to rows }
    private val retryBlocked = retryGate.blocked

    val uiState: StateFlow<ActivityUiState> = combine(
        section, currentPages, sports, session.session, retryBlocked,
    ) { selected, pages, catalog, currentSession, blocked ->
        val now = Clock.System.now()
        val citizenId = (currentSession as? SessionState.Authenticated)?.citizen?.id
        val historical = selected == ActivitySection.HISTORY
        val events = pages.first.page?.items.orEmpty().filter { it.isHistorical(now) == historical }
        val rows = pages.second.page?.items.orEmpty().filter {
            !it.isOrganizerRegistration(citizenId) && it.isHistorical(now) == historical
        }
        ActivityUiState(
            section = selected,
            own = pages.first.toCollection(events),
            registrations = pages.second.toCollection(rows),
            sports = catalog,
            isRetryBlocked = blocked,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ActivityUiState())

    fun onSectionSelected(value: ActivitySection) {
        section.value = value
    }

    fun onRefresh() {
        if (session.session.value !is SessionState.Authenticated || isRetryBlocked()) return
        ownRequest.value = ActivityPageRequest()
        registrationRequest.value = ActivityPageRequest()
        catalogRequest.value = ActivityCatalogRequest()
    }

    fun onLoadMoreOwn() {
        if (isRetryBlocked()) return
        val current = own.value.resolve(ownRequest.value)
        if (!current.canLoadMore) return
        ownRequest.value = ActivityPageRequest(current.page)
    }

    fun onLoadMoreRegistrations() {
        if (isRetryBlocked()) return
        val current = registrations.value.resolve(registrationRequest.value)
        if (!current.canLoadMore) return
        registrationRequest.value = ActivityPageRequest(current.page)
    }

    private fun observeOwn(request: ActivityPageRequest<EventBo>) = flow {
        val initial = ActivityPageResult(request)
        emit(initial)
        try {
            val page = getOwnEvents(request.page, OWN_PAGE_SIZE)
            currentCoroutineContext().ensureActive()
            val items = request.previous?.items.orEmpty().mergePage(page.events) { it.id }
            emit(initial.copy(page = ActivityPage(items, page.page, page.hasMore), isLoading = false))
        } catch (failure: NetworkFailure) {
            currentCoroutineContext().ensureActive()
            if (ownRequest.value === request) blockRetry(failure)
            emit(initial.copy(isLoading = false, error = failure.kind))
        }
    }

    private fun observeRegistrations(request: ActivityPageRequest<ActivityRegistrationRow>) = flow {
        val initial = ActivityPageResult(request)
        emit(initial)
        try {
            val page = getOwnRegistrations(request.page, REGISTRATION_PAGE_SIZE)
            val rows = page.items.chunked(DETAIL_CONCURRENCY).flatMap { batch ->
                coroutineScope {
                    batch.map { registration ->
                        async { ActivityRegistrationRow(registration, findEvent(registration.eventId)) }
                    }.awaitAll()
                }
            }
            currentCoroutineContext().ensureActive()
            val items = request.previous?.items.orEmpty().mergePage(rows) { it.registration.id }
            emit(initial.copy(page = ActivityPage(items, page.page, page.hasMore), isLoading = false))
        } catch (failure: NetworkFailure) {
            currentCoroutineContext().ensureActive()
            if (registrationRequest.value === request) blockRetry(failure)
            emit(initial.copy(isLoading = false, error = failure.kind))
        }
    }

    private suspend fun findEvent(eventId: String): EventBo? = try {
        getEvent(eventId)
    } catch (failure: NetworkFailure) {
        when (failure.kind) {
            NetworkFailure.Kind.NOT_FOUND, NetworkFailure.Kind.FORBIDDEN -> null
            else -> throw failure
        }
    }

    private fun observeSports(request: ActivityCatalogRequest) = flow {
        try {
            emit(getSports().associateBy { it.id })
        } catch (failure: NetworkFailure) {
            currentCoroutineContext().ensureActive()
            if (catalogRequest.value === request) blockRetry(failure)
            // Sport labels are optional for cards; a catalog failure cannot erase an event.
            emit(emptyMap<Long, SportBo>())
        }
    }

    private fun blockRetry(failure: NetworkFailure) = retryGate.block(failure)

    private fun isRetryBlocked(): Boolean = retryGate.isBlocked()
}
