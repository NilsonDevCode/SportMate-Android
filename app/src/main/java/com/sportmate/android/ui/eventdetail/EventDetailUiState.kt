package com.sportmate.android.ui.eventdetail

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventRegistrationBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.ui.eventdetail.state.EventDetailAction

data class EventDetailUiState(
    val event: EventBo? = null,
    val registration: EventRegistrationBo? = null,
    val sportName: String? = null,
    val isOrganizer: Boolean = false,
    val isLoading: Boolean = true,
    val action: EventDetailAction? = null,
    val completedAction: EventDetailAction? = null,
    val error: NetworkFailure.Kind? = null,
    val actionError: NetworkFailure.Kind? = null,
    val isRetryBlocked: Boolean = false,
    val canRegister: Boolean = false,
    val canCancel: Boolean = false,
    val canReconfirm: Boolean = false,
) {
    val isWorking: Boolean
        get() = isLoading || action != null
}
