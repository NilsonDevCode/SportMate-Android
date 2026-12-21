package com.sportmate.android.ui.create.state

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.NetworkFailure

data class CreateEventSubmission(
    val result: CreateEventResult = CreateEventResult.Idle,
    val validationError: Int? = null,
    val error: NetworkFailure.Kind? = null,
) {
    val isSubmitting: Boolean get() = result == CreateEventResult.Submitting
    val outcomeUncertain: Boolean get() = result == CreateEventResult.Uncertain
    val createdEvent: EventBo? get() = (result as? CreateEventResult.Created)?.event
}
