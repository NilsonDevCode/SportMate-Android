package com.sportmate.android.ui.home

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.usecase.GetEventsUseCase
import com.sportmate.android.domain.usecase.GetSportsUseCase
import com.sportmate.android.ui.home.state.HomeRequest
import com.sportmate.android.ui.home.state.HomeResult
import com.sportmate.android.ui.home.state.forRequest
import com.sportmate.android.ui.home.state.initialState
import com.sportmate.android.ui.home.state.toResidenceFilter
import com.sportmate.android.ui.home.state.withPrevious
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
private const val NO_RETRY_DELAY = 0L
private const val STOP_TIMEOUT_MILLIS = 5_000L

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getEvents: GetEventsUseCase,
    private val getSports: GetSportsUseCase,
) : ViewModel() {

    private val request = MutableStateFlow<HomeRequest?>(null)
    private val retryDeadline = MutableStateFlow(NO_RETRY_DELAY)

    private val results = request.flatMapLatest { current ->
        if (current == null) flowOf(HomeResult()) else observeEvents(current)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = HomeResult(),
    )

    private val retryBlocked = retryDeadline.flatMapLatest { deadline ->
        flow {
            val remaining = remainingMillis(deadline)
            emit(remaining > NO_RETRY_DELAY)
            if (remaining > NO_RETRY_DELAY) {
                delay(remaining)
                emit(false)
            }
        }
    }

    val uiState: StateFlow<HomeUiState> = combine(
        request, results, retryBlocked,
    ) { current, result, blocked ->
        result.forRequest(current).state.copy(isRetryBlocked = blocked)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = HomeUiState(),
    )

    fun onCitizenChanged(citizen: CitizenBo) {
        val filters = citizen.toResidenceFilter()
        val current = request.value
        if (current?.citizenId == citizen.id && current.filters == filters) return
        request.value = HomeRequest(citizen.id, filters)
    }

    fun onRefresh() {
        val current = request.value ?: return
        val state = results.value.forRequest(current).state
        if (state.isLoading || state.isLoadingMore || isRetryBlocked()) return
        request.value = HomeRequest(current.citizenId, current.filters)
    }

    fun onLoadMore() {
        val current = request.value ?: return
        val state = results.value.forRequest(current).state
        val page = state.page ?: return
        if (!page.hasMore || state.isLoading || state.isLoadingMore || isRetryBlocked()) return
        request.value = HomeRequest(current.citizenId, current.filters, page, state.sports)
    }

    private fun observeEvents(current: HomeRequest) = flow {
        val previous = current.previous
        val initial = current.initialState()
        emit(HomeResult(current, initial))
        try {
            val sports = if (previous == null) getSports().associateBy { it.id } else current.sports
            currentCoroutineContext().ensureActive()
            val next = getEvents(
                filters = current.filters,
                page = previous?.let { it.page + NEXT_PAGE_INCREMENT } ?: FIRST_PAGE,
            )
            currentCoroutineContext().ensureActive()
            emit(HomeResult(current, HomeUiState(page = next.withPrevious(previous), sports = sports)))
        } catch (failure: NetworkFailure) {
            currentCoroutineContext().ensureActive()
            if (request.value === current) blockRetry(failure)
            emit(HomeResult(current, initial.copy(
                isLoadingMore = false,
                error = failure.kind.takeIf { previous == null },
                loadMoreError = failure.kind.takeIf { previous != null },
            )))
        }
    }

    private fun blockRetry(failure: NetworkFailure) {
        if (failure.retryAfterMillis <= NO_RETRY_DELAY) return
        val now = SystemClock.elapsedRealtime()
        val deadline = now + failure.retryAfterMillis.coerceAtMost(Long.MAX_VALUE - now)
        retryDeadline.update { maxOf(it, deadline) }
    }

    private fun remainingMillis(deadline: Long): Long =
        if (deadline == NO_RETRY_DELAY) NO_RETRY_DELAY
        else (deadline - SystemClock.elapsedRealtime()).coerceAtLeast(NO_RETRY_DELAY)

    private fun isRetryBlocked(): Boolean = remainingMillis(retryDeadline.value) > NO_RETRY_DELAY
}
