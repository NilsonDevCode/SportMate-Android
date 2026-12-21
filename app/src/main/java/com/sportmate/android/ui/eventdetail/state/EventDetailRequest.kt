package com.sportmate.android.ui.eventdetail.state

import com.sportmate.android.ui.eventdetail.EventDetailUiState

// Identity matters: retrying the same event must emit a new request.
internal class EventDetailRequest(
    val eventId: String,
    val citizenId: String,
    val action: EventDetailAction? = null,
    val revision: Long? = null,
    val previous: EventDetailUiState? = null,
)
