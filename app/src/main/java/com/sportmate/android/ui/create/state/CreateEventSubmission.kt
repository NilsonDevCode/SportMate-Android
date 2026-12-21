package com.sportmate.android.ui.create.state

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.NetworkFailure

data class CreateEventSubmission(
    val isSubmitting: Boolean = false,
    val validationError: Int? = null,
    val error: NetworkFailure.Kind? = null,
    val outcomeUncertain: Boolean = false,
    val createdEvent: EventBo? = null,
)
