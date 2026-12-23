package com.sportmate.android.ui.activity.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportmate.android.domain.model.EventHistoryMutation
import com.sportmate.android.domain.model.EventHistoryScope
import com.sportmate.android.domain.model.MAX_HISTORY_SELECTION
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.isMutationOutcomeUncertain
import com.sportmate.android.domain.model.mergeLatest
import com.sportmate.android.domain.usecase.GetEventHistoryUseCase
import com.sportmate.android.domain.usecase.MutateEventHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private const val PAGE_SIZE = 20
private const val FIRST_PAGE = 0
private const val NEXT_PAGE = 1

@HiltViewModel
class EventHistoryViewModel @Inject constructor(
    private val getHistory: GetEventHistoryUseCase,
    private val mutate: MutateEventHistoryUseCase,
) : ViewModel() {
    val uiState: StateFlow<EventHistoryUiState>
        field = MutableStateFlow(EventHistoryUiState())

    fun refresh() = load(false)
    fun more() = load(true)

    fun filter(scope: EventHistoryScope) {
        if (uiState.value.loading || uiState.value.working) return
        uiState.value = EventHistoryUiState(scope = scope)
        refresh()
    }

    fun toggle(id: String) {
        val state = uiState.value
        if (state.loading || state.working || state.events.none { it.id == id }) return
        val selected = if (id in state.selected) state.selected - id
        else if (state.selected.size < MAX_HISTORY_SELECTION) state.selected + id else state.selected
        uiState.value = state.copy(selected = selected)
    }

    fun request(action: EventHistoryMutation) {
        val state = uiState.value
        if (state.loading || state.working || state.uncertain) return
        val allowed = when (action) {
            is EventHistoryMutation.Delete -> state.events.any { it.id == action.eventId }
            is EventHistoryMutation.DeleteMultiple -> action.eventIds.isNotEmpty() && action.eventIds.all { id -> state.events.any { it.id == id } }
            is EventHistoryMutation.Clear -> true
        }
        if (allowed) uiState.value = state.copy(confirmation = action)
    }

    fun dismiss() { uiState.value = uiState.value.copy(confirmation = null) }

    fun confirm() {
        val state = uiState.value
        val action = state.confirmation ?: return
        if (state.loading || state.working) return
        uiState.value = state.copy(confirmation = null, working = true, error = null)
        viewModelScope.launch {
            try {
                mutate(action)
                uiState.value = EventHistoryUiState(scope = state.scope)
                refresh()
            } catch (failure: NetworkFailure) {
                uiState.value = state.copy(confirmation = null, working = false, error = failure.kind,
                    uncertain = failure.kind.isMutationOutcomeUncertain())
            }
        }
    }

    private fun load(append: Boolean) {
        val state = uiState.value
        if (state.loading || state.working || (append && !state.hasMore)) return
        val page = if (append) state.page + NEXT_PAGE else FIRST_PAGE
        uiState.value = state.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                val result = getHistory(state.scope, page, PAGE_SIZE)
                val events = if (append) state.events.mergeLatest(result.events) { it.id } else result.events
                uiState.value = state.copy(events = events, selected = state.selected.intersect(events.map { it.id }.toSet()),
                    page = result.page, hasMore = result.hasMore, total = result.totalElements, loading = false, error = null, uncertain = false)
            } catch (failure: NetworkFailure) {
                uiState.value = state.copy(loading = false, error = failure.kind)
            }
        }
    }
}
