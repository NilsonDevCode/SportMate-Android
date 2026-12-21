package com.sportmate.android.ui.create

import com.sportmate.android.domain.model.LocationSearchBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SportBo
import com.sportmate.android.ui.create.form.CreateEventForm
import com.sportmate.android.ui.create.state.CreateEventSubmission

data class CreateEventUiState(
    val form: CreateEventForm = CreateEventForm(),
    val sports: List<SportBo> = emptyList(),
    val isLoadingSports: Boolean = true,
    val sportsError: NetworkFailure.Kind? = null,
    val locations: LocationSearchBo? = null,
    val isSearchingLocations: Boolean = false,
    val locationError: NetworkFailure.Kind? = null,
    val submission: CreateEventSubmission = CreateEventSubmission(),
    val isRetryBlocked: Boolean = false,
) {
    val canSubmit: Boolean
        get() = !submission.isSubmitting && !submission.outcomeUncertain &&
            submission.createdEvent == null && !isRetryBlocked
}
