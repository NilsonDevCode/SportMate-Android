package com.sportmate.android.ui.activity.history

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventHistoryMutation
import com.sportmate.android.domain.model.EventHistoryScope
import com.sportmate.android.domain.model.NetworkFailure

data class EventHistoryUiState(
    val scope: EventHistoryScope = EventHistoryScope.ALL,
    val events: List<EventBo> = emptyList(),
    val selected: Set<String> = emptySet(),
    val confirmation: EventHistoryMutation? = null,
    val page: Int = 0,
    val hasMore: Boolean = false,
    val total: Long = 0,
    val loading: Boolean = false,
    val working: Boolean = false,
    val error: NetworkFailure.Kind? = null,
    val uncertain: Boolean = false,
)
