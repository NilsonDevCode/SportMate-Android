package com.sportmate.android.ui.eventdetail.state

import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.domain.model.RegistrationStatus
import com.sportmate.android.ui.eventdetail.EventDetailUiState
import kotlin.time.Instant

private const val NO_PLACES = 0L

internal fun EventDetailRequest?.initialState(): EventDetailUiState =
    this?.previous?.copy(
        isLoading = true,
        action = action,
        completedAction = null,
        error = null,
        actionError = null,
        isRetryBlocked = false,
    ) ?: EventDetailUiState()

internal fun EventDetailResult.resolve(request: EventDetailRequest?): EventDetailUiState =
    if (this.request === request) state else request.initialState()

// UI eligibility only; the server authorizes every operation.
internal fun EventDetailUiState.canPerform(action: EventDetailAction, now: Instant): Boolean {
    val current = event ?: return false
    if (isWorking || isRetryBlocked || error != null || isOrganizer) return false
    if (current.status != EventStatus.PUBLISHED || current.startsAt <= now) return false
    return when (action) {
        EventDetailAction.REGISTER -> current.availablePlaces > NO_PLACES &&
            (registration == null || registration.status == RegistrationStatus.CANCELLED)
        EventDetailAction.CANCEL -> registration?.status == RegistrationStatus.CONFIRMED ||
            registration?.status == RegistrationStatus.PENDING_RECONFIRMATION
        EventDetailAction.RECONFIRM -> registration?.status == RegistrationStatus.PENDING_RECONFIRMATION &&
            registration.reconfirmationRevision != null
    }
}
