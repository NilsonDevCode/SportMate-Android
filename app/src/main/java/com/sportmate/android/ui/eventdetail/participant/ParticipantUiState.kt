package com.sportmate.android.ui.eventdetail.participant

import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.ParticipantDetailsBo

data class ParticipantUiState(
    val eventId: String? = null,
    val items: List<ParticipantDetailsBo> = emptyList(),
    val page: Int = 0,
    val totalPages: Int = 0,
    val isLoading: Boolean = false,
    val isExpelling: Boolean = false,
    val pendingExpulsion: ParticipantDetailsBo? = null,
    val error: NetworkFailure.Kind? = null,
    val mutationError: NetworkFailure.Kind? = null,
    val needsEventRefresh: Boolean = false,
)
