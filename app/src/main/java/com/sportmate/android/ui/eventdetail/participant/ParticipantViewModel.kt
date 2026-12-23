package com.sportmate.android.ui.eventdetail.participant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.domain.model.isMutationOutcomeUncertain
import com.sportmate.android.domain.usecase.ExpelParticipantUseCase
import com.sportmate.android.domain.usecase.GetActiveParticipantsUseCase
import com.sportmate.android.domain.usecase.SessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private const val PAGE_SIZE = 20
private const val FIRST_PAGE = 0
private const val PAGE_STEP = 1

@HiltViewModel
class ParticipantViewModel @Inject constructor(
    private val getParticipants: GetActiveParticipantsUseCase,
    private val expelParticipant: ExpelParticipantUseCase,
    private val session: SessionUseCase,
) : ViewModel() {
    val uiState: StateFlow<ParticipantUiState>
        field = MutableStateFlow(ParticipantUiState())

    private var ownerId: String? = null

    fun open(eventId: String) {
        val citizen = citizenId() ?: return
        if (uiState.value.eventId == eventId && ownerId == citizen) return
        ownerId = citizen
        uiState.value = ParticipantUiState(eventId = eventId)
        load(FIRST_PAGE)
    }

    fun acknowledgeEventRefresh(eventId: String) {
        val current = uiState.value
        if (current.eventId == eventId && ownerId == citizenId() && current.needsEventRefresh) {
            uiState.value = current.copy(needsEventRefresh = false)
        }
    }

    fun refresh() = load(uiState.value.page)
    fun previousPage() = load(uiState.value.page - PAGE_STEP)
    fun nextPage() = load(uiState.value.page + PAGE_STEP)

    private fun load(page: Int) {
        val current = uiState.value
        val eventId = current.eventId ?: return
        val owner = ownerId ?: return
        if (!matches(eventId, owner) || current.isLoading || current.isExpelling || page < FIRST_PAGE) return
        uiState.value = current.copy(isLoading = true, error = null, pendingExpulsion = null)
        viewModelScope.launch {
            try {
                reload(eventId, owner, page)
            } finally {
                if (matches(eventId, owner)) uiState.value = uiState.value.copy(isLoading = false)
            }
        }
    }

    private suspend fun reload(eventId: String, owner: String, page: Int) {
        try {
            var result = getParticipants(eventId, page, PAGE_SIZE)
            if (page > FIRST_PAGE && result.items.isEmpty()) {
                result = getParticipants(eventId, (result.totalPages - PAGE_STEP).coerceAtLeast(FIRST_PAGE), PAGE_SIZE)
            }
            currentCoroutineContext().ensureActive()
            if (matches(eventId, owner)) uiState.value = uiState.value.copy(
                items = result.items, page = result.page, totalPages = result.totalPages,
                isLoading = false, isExpelling = false, error = null,
            )
        } catch (failure: NetworkFailure) {
            currentCoroutineContext().ensureActive()
            if (matches(eventId, owner)) uiState.value = uiState.value.copy(
                items = emptyList(), isLoading = false, isExpelling = false, error = failure.kind,
            )
        }
    }

    fun requestExpulsion(registrationId: String) {
        val current = uiState.value
        if (current.isLoading || current.isExpelling || current.needsEventRefresh || ownerId != citizenId()) return
        val participant = current.items.firstOrNull { it.registrationId == registrationId && it.canExpel } ?: return
        uiState.value = current.copy(pendingExpulsion = participant, mutationError = null)
    }

    fun dismissExpulsion() {
        uiState.value = uiState.value.copy(pendingExpulsion = null)
    }

    fun confirmExpulsion() {
        val current = uiState.value
        val eventId = current.eventId ?: return
        val owner = ownerId ?: return
        val participant = current.pendingExpulsion ?: return
        if (!matches(eventId, owner) || current.isLoading || current.isExpelling || current.needsEventRefresh || !participant.canExpel) return
        uiState.value = current.copy(isExpelling = true, pendingExpulsion = null, mutationError = null)
        viewModelScope.launch {
            var reconcile = false
            try {
                try {
                    expelParticipant(eventId, participant.registrationId)
                    reconcile = true
                } catch (failure: NetworkFailure) {
                    currentCoroutineContext().ensureActive()
                    reconcile = failure.kind.isMutationOutcomeUncertain()
                    if (matches(eventId, owner)) uiState.value = uiState.value.copy(mutationError = failure.kind)
                }
                // Read the authoritative list even after a rejected mutation; do not replay DELETE.
                if (matches(eventId, owner)) reload(eventId, owner, current.page)
            } finally {
                if (matches(eventId, owner)) uiState.value = uiState.value.copy(
                    isLoading = false,
                    isExpelling = false,
                    needsEventRefresh = uiState.value.needsEventRefresh || reconcile,
                )
            }
        }
    }

    private fun citizenId(): String? = (session.session.value as? SessionState.Authenticated)?.citizen?.id

    private fun matches(eventId: String, owner: String): Boolean =
        uiState.value.eventId == eventId && ownerId == owner && citizenId() == owner
}
