package com.sportmate.android.ui.eventdetail.state

import com.sportmate.android.ui.eventdetail.EventDetailUiState

internal data class EventDetailResult(
    val request: EventDetailRequest? = null,
    val state: EventDetailUiState = EventDetailUiState(),
)
