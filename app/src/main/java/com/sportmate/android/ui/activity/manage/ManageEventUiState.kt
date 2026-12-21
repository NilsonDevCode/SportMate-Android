package com.sportmate.android.ui.activity.manage

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.LocationSearchBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SportBo
import com.sportmate.android.ui.activity.manage.form.ManageEventDraft
import com.sportmate.android.ui.activity.manage.state.ManageEventSubmission

data class ManageEventUiState(
    val event: EventBo? = null,
    val draft: ManageEventDraft = ManageEventDraft(),
    val sports: List<SportBo> = emptyList(),
    val locations: LocationSearchBo? = null,
    val isSearchingLocations: Boolean = false,
    val locationError: NetworkFailure.Kind? = null,
    val isLoading: Boolean = true,
    val loadError: NetworkFailure.Kind? = null,
    val submission: ManageEventSubmission = ManageEventSubmission(),
    val isRetryBlocked: Boolean = false,
    val canEdit: Boolean = false,
)
