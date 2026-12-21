package com.sportmate.android.ui.activity

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.SportBo
import com.sportmate.android.ui.activity.state.ActivityCollection
import com.sportmate.android.ui.activity.state.ActivityRegistrationRow
import com.sportmate.android.ui.activity.state.ActivitySection

data class ActivityUiState(
    val section: ActivitySection = ActivitySection.CREATED,
    val own: ActivityCollection<EventBo> = ActivityCollection(),
    val registrations: ActivityCollection<ActivityRegistrationRow> = ActivityCollection(),
    val sports: Map<Long, SportBo> = emptyMap(),
    val isRetryBlocked: Boolean = false,
)
